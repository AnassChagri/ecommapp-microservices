package com.ecommapp.inventoryservice.Dto.stock;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReserveStockRequest(
        @NotBlank(message = "Order ID is required")
        String orderId,
        @NotBlank(message = "Order Item ID is required")
        String orderItemId,
        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be greater than 0")
        Integer quantity
) {
}
