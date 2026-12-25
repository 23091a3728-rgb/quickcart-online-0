package com.quickcart.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record StaffOrder(Long id, String orderNumber, String status, BigDecimal total, Instant createdAt,
        Instant completedAt, String customerName, String customerPhone, String employeeName, List<Item> items) {
    public record Item(Long id, String name, int quantity, boolean collected, boolean unavailable) {
    }
}
