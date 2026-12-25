package com.quickcart.security;

import java.security.SecureRandom;
import java.time.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/** Login tokens held in memory for 8 hours. A server restart logs everyone out. */
@Component
public class TokenService {
    private record Session(AuthUser user, Instant expires) {
    }

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public String create(AuthUser user) {
        sessions.values().removeIf(s -> s.expires().isBefore(Instant.now()));
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.put(token, new Session(user, Instant.now().plus(Duration.ofHours(8))));
        return token;
    }

    public Optional<AuthUser> find(String token) {
        return Optional.ofNullable(sessions.get(token))
                .filter(s -> s.expires().isAfter(Instant.now())).map(Session::user);
    }

    public void remove(String token) {
        sessions.remove(token);
    }
}
