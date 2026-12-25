package com.quickcart.controller;

import com.quickcart.dto.*;
import com.quickcart.security.AuthUser;
import com.quickcart.service.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartService carts;

    public CartController(CartService carts) {
        this.carts = carts;
    }

    @GetMapping
    public CartResponse view(@AuthenticationPrincipal AuthUser user) {
        return carts.view(user.id());
    }

    @PostMapping("/items")
    public CartResponse add(@AuthenticationPrincipal AuthUser user, @Valid @RequestBody CartRequest r) {
        carts.add(user.id(), r.productId(), r.quantity());
        return carts.view(user.id());
    }

    @PutMapping("/items/{itemId}")
    public CartResponse change(@AuthenticationPrincipal AuthUser user, @PathVariable Long itemId,
            @Valid @RequestBody CartRequest r) {
        carts.change(user.id(), itemId, r.quantity());
        return carts.view(user.id());
    }

    @DeleteMapping("/items/{itemId}")
    public CartResponse remove(@AuthenticationPrincipal AuthUser user, @PathVariable Long itemId) {
        carts.change(user.id(), itemId, 0);
        return carts.view(user.id());
    }
}
