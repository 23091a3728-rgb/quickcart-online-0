package com.quickcart.service;

import com.quickcart.dto.*;
import com.quickcart.entity.*;
import com.quickcart.exception.NotFoundException;
import com.quickcart.repository.*;
import com.quickcart.security.*;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final CustomerRepository customers;
    private final ShopOwnerRepository owners;
    private final EmployeeRepository employees;
    private final PasswordEncoder encoder;
    private final TokenService tokens;

    public AuthService(CustomerRepository customers, ShopOwnerRepository owners, EmployeeRepository employees,
            PasswordEncoder encoder, TokenService tokens) {
        this.customers = customers;
        this.owners = owners;
        this.employees = employees;
        this.encoder = encoder;
        this.tokens = tokens;
    }

    public AuthResponse customerLogin(LoginRequest r) {
        limit(r.phone());
        Customer u = customers.findByPhone(r.phone()).orElseThrow(this::bad);
        check(r.password(), u.getPasswordHash(), true);
        return issue(u.getId(), "CUSTOMER");
    }

    public AuthResponse ownerLogin(LoginRequest r) {
        limit(r.phone());
        ShopOwner u = owners.findByPhone(r.phone()).orElseThrow(this::bad);
        check(r.password(), u.getPasswordHash(), true);
        return issue(u.getId(), "OWNER");
    }

    public AuthResponse employeeLogin(LoginRequest r) {
        limit(r.phone());
        Employee u = employees.findByPhone(r.phone()).orElseThrow(this::bad);
        check(r.password(), u.getPasswordHash(), u.isActive());
        return issue(u.getId(), "EMPLOYEE");
    }

    public ProfileResponse customerProfile(Long id) {
        Customer c = customers.findById(id).orElseThrow(() -> new NotFoundException("Customer not found"));
        return new ProfileResponse(c.getId(), c.getName(), c.getPhone());
    }

    private void check(String raw, String hash, boolean active) {
        if (!encoder.matches(raw, hash) || !active) throw bad();
    }

    private BadCredentialsException bad() {
        return new BadCredentialsException("Wrong phone number or password");
    }

    private AuthResponse issue(Long id, String role) {
        return new AuthResponse(tokens.create(new AuthUser(id, role)), role);
    }

    private final java.util.Map<String, java.util.List<java.time.Instant>> attempts =
            new java.util.concurrent.ConcurrentHashMap<>();

    /** At most 10 login attempts per phone number in 15 minutes. */
    private void limit(String phone) {
        var cutoff = java.time.Instant.now().minusSeconds(900);
        attempts.compute(phone, (key, times) -> {
            var recent = new java.util.ArrayList<java.time.Instant>(times == null ? java.util.List.of() : times);
            recent.removeIf(t -> t.isBefore(cutoff));
            if (recent.size() >= 10)
                throw new com.quickcart.exception.BusinessException("Too many attempts. Try again in 15 minutes.");
            recent.add(java.time.Instant.now());
            return recent;
        });
    }
}
