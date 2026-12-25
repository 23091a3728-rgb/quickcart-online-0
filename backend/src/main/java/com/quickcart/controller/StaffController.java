package com.quickcart.controller;

import com.quickcart.dto.*;
import com.quickcart.security.AuthUser;
import com.quickcart.service.*;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class StaffController {
    private final OrderService orders;
    private final AccountService accounts;

    public StaffController(OrderService orders, AccountService accounts) {
        this.orders = orders;
        this.accounts = accounts;
    }

    public record Assign(Long employeeId) {
    }

    public record Collect(boolean available) {
    }

    @GetMapping("/orders/shop")
    public List<StaffOrder> shop(@AuthenticationPrincipal AuthUser user) {
        return orders.forOwner(user.id());
    }

    @PutMapping("/orders/{id}/accept")
    public void accept(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        orders.accept(user.id(), id);
    }

    @PutMapping("/orders/{id}/reject")
    public void reject(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        orders.reject(user.id(), id);
    }

    @PutMapping("/orders/{id}/assign")
    public void assign(@AuthenticationPrincipal AuthUser user, @PathVariable Long id, @RequestBody Assign r) {
        orders.assign(user.id(), id, r.employeeId());
    }

    @GetMapping("/employees")
    public List<IdResponse> employees(@AuthenticationPrincipal AuthUser user) {
        return accounts.employees(user.id());
    }

    @DeleteMapping("/employees/{id}")
    public void remove(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        accounts.deactivate(user.id(), id);
    }

    @GetMapping("/employees/orders")
    public List<StaffOrder> mine(@AuthenticationPrincipal AuthUser user) {
        return orders.forEmployee(user.id());
    }

    @PutMapping("/employees/orders/{orderId}/items/{itemId}/collect")
    public void collect(@AuthenticationPrincipal AuthUser user, @PathVariable Long orderId,
            @PathVariable Long itemId, @RequestBody Collect r) {
        orders.markItem(user.id(), orderId, itemId, r.available());
    }

    @PutMapping("/employees/orders/{orderId}/packing")
    public void packing(@AuthenticationPrincipal AuthUser user, @PathVariable Long orderId) {
        orders.startPacking(user.id(), orderId);
    }

    @PutMapping("/orders/{id}/ready")
    public void ready(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        orders.ready(user.id(), id);
    }
}
