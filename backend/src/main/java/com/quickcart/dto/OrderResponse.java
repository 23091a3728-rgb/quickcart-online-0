package com.quickcart.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(Long id, String orderNumber, String shopName, String status, BigDecimal total,
        Instant createdAt, String pickupToken, List<Line> items) {
    public record Line(String name, BigDecimal price, int quantity) {
    }
}
