package com.quickcart.controller;

import com.quickcart.dto.*;
import com.quickcart.security.*;
import com.quickcart.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AccountService accounts;
    private final AuthService auth;
    private final TokenService tokens;

    public AuthController(AccountService accounts, AuthService auth, TokenService tokens) {
        this.accounts = accounts;
        this.auth = auth;
        this.tokens = tokens;
    }

    @PostMapping("/customers/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfileResponse registerCustomer(@Valid @RequestBody RegisterRequest r) {
        var c = accounts.registerCustomer(r.name(), r.phone(), r.password());
        return new ProfileResponse(c.getId(), c.getName(), c.getPhone());
    }

    @PostMapping("/owners/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfileResponse registerOwner(@Valid @RequestBody RegisterRequest r) {
        var o = accounts.registerOwner(r.name(), r.phone(), r.password());
        return new ProfileResponse(o.getId(), o.getName(), o.getPhone());
    }

    @PostMapping("/customers/login")
    public AuthResponse customerLogin(@Valid @RequestBody LoginRequest r) {
        return auth.customerLogin(r);
    }

    @PostMapping("/owners/login")
    public AuthResponse ownerLogin(@Valid @RequestBody LoginRequest r) {
        return auth.ownerLogin(r);
    }

    @PostMapping("/employees/login")
    public AuthResponse employeeLogin(@Valid @RequestBody LoginRequest r) {
        return auth.employeeLogin(r);
    }

    @GetMapping("/customers/profile")
    public ProfileResponse profile(@AuthenticationPrincipal AuthUser user) {
        return auth.customerProfile(user.id());
    }

    @PostMapping("/auth/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestHeader("Authorization") String header) {
        tokens.remove(header.substring(7));
    }
}
