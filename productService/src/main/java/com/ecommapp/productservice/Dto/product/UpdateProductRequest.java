package com.ecommapp.productservice.Dto.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record UpdateProductRequest(
        @NotBlank(message = "Product name is required")
        String name,
        String description,
        @NotNull(message = "Product price is required")
        @Positive(message = "Price must be positive")
        BigDecimal price,
        @NotBlank(message = "Product category is required")
        String categoryId,
        String imageUrl
) {
}
