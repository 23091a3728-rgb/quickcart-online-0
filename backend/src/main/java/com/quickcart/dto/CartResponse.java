package com.quickcart.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(List<Line> items, BigDecimal total) {
    public record Line(Long itemId, String name, BigDecimal price, int quantity) {
    }
}
