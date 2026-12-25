package com.quickcart.controller;

import com.quickcart.dto.*;
import com.quickcart.security.*;
import com.quickcart.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public class EmployeeController {
    private final AccountService accounts;

    public EmployeeController(AccountService accounts) {
        this.accounts = accounts;
    }

    @PostMapping("/api/employees")
    @ResponseStatus(HttpStatus.CREATED)
    public IdResponse create(@AuthenticationPrincipal AuthUser user, @Valid @RequestBody EmployeeRequest r) {
        var e = accounts.addEmployee(user.id(), r.shopId(), r.name(), r.phone(), r.password());
        return new IdResponse(e.getId(), e.getName());
    }
}
