package com.quickcart.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record StockRequest(@NotNull @DecimalMin("0") @Digits(integer = 8, fraction = 2) BigDecimal price, @Min(0) int stock) {
}
