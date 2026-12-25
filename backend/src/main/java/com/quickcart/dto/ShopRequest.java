package com.quickcart.dto;

import jakarta.validation.constraints.*;

public record ShopRequest(@NotBlank @Size(max = 150) String name, @NotBlank @Size(max = 300) String address,
        @NotNull @Min(-90) @Max(90) Double latitude, @NotNull @Min(-180) @Max(180) Double longitude) {
}
