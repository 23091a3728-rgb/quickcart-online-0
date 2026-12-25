package com.quickcart.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import com.quickcart.enums.ProductShape;

public record ProductRequest(@NotNull Long shopId, @NotBlank @Size(max = 150) String name, @NotBlank @Size(max = 80) String category,
        @NotNull @DecimalMin("0") @Digits(integer = 8, fraction = 2) BigDecimal price, @Min(0) int stock,
        @Size(max = 500) @Pattern(regexp = "(https://.*)?", message = "must start with https://") String imageUrl, @Size(max = 500) @Pattern(regexp = "(https://.*)?", message = "must start with https://") String modelUrl, @NotNull ProductShape shape) {
}
