package com.quickcart.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CartRequest(Long productId, @Min(1) @Max(99) int quantity) {
}
