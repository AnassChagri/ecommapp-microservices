package com.ecommapp.productservice.Dto.category;

import java.time.Instant;

public record CategoryResponse(
        String id,
        String name,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
