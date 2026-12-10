package com.ecommapp.orderservice.Dto.inventory;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReserveStockRequest(
        @NotBlank
        String orderId,
        @NotBlank
        String orderItemId,
        @NotNull @Min(1)
        Integer quantity
) {
}
