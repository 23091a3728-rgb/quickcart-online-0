package com.quickcart.service;

import com.quickcart.entity.*;
import com.quickcart.enums.*;
import com.quickcart.exception.*;
import com.quickcart.repository.*;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.*;
import java.util.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AccountService {
    private final CustomerRepository customerRepository;
    private final ShopOwnerRepository shopOwnerRepository;
    private final EmployeeRepository employeeRepository;
    private final ShopRepository shopRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountService(CustomerRepository customerRepository, ShopOwnerRepository shopOwnerRepository, EmployeeRepository employeeRepository, ShopRepository shopRepository, PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.shopOwnerRepository = shopOwnerRepository;
        this.employeeRepository = employeeRepository;
        this.shopRepository = shopRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Customer registerCustomer(String name, String phone, String password) {
        if (customerRepository.existsByPhone(phone)) throw new BusinessException("Phone already registered");
        Customer c = new Customer();
        c.setName(name);
        c.setPhone(phone);
        c.setPasswordHash(passwordEncoder.encode(password));
        return customerRepository.save(c);
    }

    public ShopOwner registerOwner(String name, String phone, String password) {
        if (shopOwnerRepository.existsByPhone(phone)) throw new BusinessException("Phone already registered");
        ShopOwner o = new ShopOwner();
        o.setName(name);
        o.setPhone(phone);
        o.setPasswordHash(passwordEncoder.encode(password));
        return shopOwnerRepository.save(o);
    }

    public Employee addEmployee(Long ownerId, Long shopId, String name, String phone, String password) {
        Shop shop = shopRepository.findById(shopId).orElseThrow(() -> new NotFoundException("Shop not found"));
        if (!shop.getOwner().getId().equals(ownerId)) throw new BusinessException("Not your shop");
        if (employeeRepository.existsByPhone(phone)) throw new BusinessException("Phone already registered");
        Employee e = new Employee();
        e.setShop(shop);
        e.setName(name);
        e.setPhone(phone);
        e.setPasswordHash(passwordEncoder.encode(password));
        return employeeRepository.save(e);
    }

    @Transactional(readOnly = true)
    public List<com.quickcart.dto.IdResponse> employees(Long ownerId) {
        return employeeRepository.findByShopOwnerId(ownerId).stream().filter(Employee::isActive)
                .map(e -> new com.quickcart.dto.IdResponse(e.getId(), e.getName() + " (" + e.getShop().getName() + ")"))
                .toList();
    }

    public void deactivate(Long ownerId, Long employeeId) {
        Employee e = employeeRepository.findById(employeeId)
                .filter(x -> x.getShop().getOwner().getId().equals(ownerId))
                .orElseThrow(() -> new NotFoundException("Employee not found"));
        e.setActive(false);
    }
}
