package com.quickcart.config;

import com.quickcart.dto.LiveEvent;
import com.quickcart.security.TokenService;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.socket.*;
import org.springframework.web.socket.config.annotation.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/** The browser connects to /ws and sends its login token as the first message. */
@Configuration
@EnableWebSocket
public class LiveSocket extends TextWebSocketHandler implements WebSocketConfigurer {
    private final Map<WebSocketSession, String> sessions = new ConcurrentHashMap<>();
    private final TokenService tokens;

    public LiveSocket(TokenService tokens) {
        this.tokens = tokens;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(this, "/ws");
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        if (tokens.find(message.getPayload()).isPresent()) sessions.put(session, message.getPayload());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
    }

    /** Runs only after the database change is saved. */
    @TransactionalEventListener
    public void push(LiveEvent event) {
        sessions.forEach((session, token) -> tokens.find(token)
                .filter(u -> u.role().equals(event.role()) && u.id().equals(event.userId()))
                .ifPresent(u -> {
                    try {
                        synchronized (session) {
                            session.sendMessage(new TextMessage(event.message()));
                        }
                    } catch (IOException | IllegalStateException e) {
                        sessions.remove(session);
                    }
                }));
    }
}
