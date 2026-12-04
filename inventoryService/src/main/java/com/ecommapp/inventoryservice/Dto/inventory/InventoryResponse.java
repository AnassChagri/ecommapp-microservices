package com.ecommapp.inventoryservice.Dto.inventory;

import java.time.Instant;

public record InventoryResponse(
        Long id,
        String productId,
        Integer availableQuantity,
        Integer reservedQuantity,
        Instant createdAt,
        Instant updatedAt
) {
}
