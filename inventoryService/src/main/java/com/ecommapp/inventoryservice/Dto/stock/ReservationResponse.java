package com.ecommapp.inventoryservice.Dto.stock;

import com.ecommapp.inventoryservice.Model.ReservationStatus;

import java.time.Instant;

public record ReservationResponse(
        Long id,
        String orderId,
        String orderItemId,
        String productId,
        Integer quantity,
        ReservationStatus status,
        Instant createdAt
) {
}
