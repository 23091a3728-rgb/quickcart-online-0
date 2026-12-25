package com.quickcart.controller;

import com.quickcart.dto.*;
import com.quickcart.security.*;
import com.quickcart.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public class ShopController {
    private final ShopService shops;

    public ShopController(ShopService shops) {
        this.shops = shops;
    }

    @GetMapping("/api/shops/nearby")
    public java.util.List<ShopResponse> nearby(@RequestParam double lat, @RequestParam double lng,
            @RequestParam(defaultValue = "10") double radiusKm) {
        return shops.nearby(lat, lng, radiusKm).stream().map(this::view).toList();
    }

    @GetMapping("/api/shops/search")
    public java.util.List<ShopResponse> search(@RequestParam(defaultValue = "") String name) {
        return shops.search(name).stream().map(this::view).toList();
    }

    @GetMapping("/api/shops/{id}")
    public ShopResponse get(@PathVariable Long id) {
        return view(shops.get(id));
    }

    private ShopResponse view(com.quickcart.entity.Shop s) {
        return new ShopResponse(s.getId(), s.getName(), s.getAddress(), s.getLatitude(), s.getLongitude());
    }

    @PostMapping("/api/shops")
    @ResponseStatus(HttpStatus.CREATED)
    public IdResponse create(@AuthenticationPrincipal AuthUser user, @Valid @RequestBody ShopRequest r) {
        var s = shops.register(user.id(), r.name(), r.address(), r.latitude(), r.longitude());
        return new IdResponse(s.getId(), s.getName());
    }
}
