package com.ecommapp.productservice.Dto.product;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        String id,
        String name,
        String description,
        BigDecimal price,
        String categoryId,
        String categoryName,
        boolean categoryActive,
        String imageUrl,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
