package com.quickcart.dto;

import java.time.Instant;

public record HealthResponse(String status, String application, Instant time) {
}
