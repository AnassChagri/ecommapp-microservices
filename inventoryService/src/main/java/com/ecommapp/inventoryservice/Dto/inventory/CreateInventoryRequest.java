package com.ecommapp.inventoryservice.Dto.inventory;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateInventoryRequest(
        @NotBlank(message = "Product ID is required")
        String productId,
        @NotNull(message = "Available quantity is required")
        @Min(value = 0, message = "Quantity cannot be negative")
        Integer availableQuantity
) {
}
