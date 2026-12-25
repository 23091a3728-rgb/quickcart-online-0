package com.quickcart.dto;

import jakarta.validation.constraints.*;

public record EmployeeRequest(@NotNull Long shopId, @NotBlank @Size(max = 150) String name,
        @NotNull @Pattern(regexp = "[6-9][0-9]{9}", message = "must be a 10-digit mobile number") String phone,
        @NotNull @Size(min = 8, max = 72) String password) {
}
