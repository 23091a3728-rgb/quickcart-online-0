package com.quickcart.controller;

import com.quickcart.dto.OrderResponse;
import com.quickcart.security.AuthUser;
import com.quickcart.service.OrderService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orders;

    private final com.quickcart.service.QRCodeService qr;

    public OrderController(OrderService orders, com.quickcart.service.QRCodeService qr) {
        this.qr = qr;
        this.orders = orders;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse place(@AuthenticationPrincipal AuthUser user) {
        return orders.details(user.id(), orders.place(user.id()).getId());
    }

    @GetMapping("/customer")
    public List<OrderResponse> history(@AuthenticationPrincipal AuthUser user) {
        return orders.history(user.id());
    }

    @GetMapping("/{orderId}")
    public OrderResponse details(@AuthenticationPrincipal AuthUser user, @PathVariable Long orderId) {
        return orders.details(user.id(), orderId);
    }

    @GetMapping(value = "/{orderId}/qr", produces = "image/png")
    public byte[] qr(@AuthenticationPrincipal AuthUser user, @PathVariable Long orderId) {
        return qr.png(orders.details(user.id(), orderId).pickupToken());
    }

    @PostMapping("/verify-qr")
    public OrderResponse verify(@AuthenticationPrincipal AuthUser user,
            @jakarta.validation.Valid @RequestBody com.quickcart.dto.TokenRequest r) {
        return orders.verify(user.id(), r.token());
    }

    @PutMapping("/{orderId}/complete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void complete(@AuthenticationPrincipal AuthUser user, @PathVariable Long orderId,
            @jakarta.validation.Valid @RequestBody com.quickcart.dto.TokenRequest r) {
        orders.complete(user.id(), orderId, r.token());
    }
}
