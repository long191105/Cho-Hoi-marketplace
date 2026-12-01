package com.example.demo.dto;

import java.math.BigDecimal;
import java.util.Map;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenerateDescriptionRequest(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 80) String category,
        @DecimalMin("0.0") BigDecimal price,
        @Size(max = 160) String location,
        @Size(max = 20) Map<@NotBlank @Size(max = 40) String, @NotBlank @Size(max = 240) String> attributes) {
}
