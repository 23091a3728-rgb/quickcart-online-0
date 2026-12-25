package com.quickcart.dto;

import jakarta.validation.constraints.*;

public record TokenRequest(@NotBlank @Size(max = 64) String token) {
}
