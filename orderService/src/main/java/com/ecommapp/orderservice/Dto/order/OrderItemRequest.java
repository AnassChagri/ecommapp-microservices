package com.ecommapp.orderservice.Dto.order;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OrderItemRequest(
        @NotBlank(message = "Product is required")
        String productId,
        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity mus be greater than 0")
        Integer quantity
) {
}
