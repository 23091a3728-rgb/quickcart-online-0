package com.quickcart.dto;

import java.math.BigDecimal;

public record ProductResponse(Long id, String name, String category, BigDecimal price, int stock,
        String imageUrl, String modelUrl, String shape) {
}
