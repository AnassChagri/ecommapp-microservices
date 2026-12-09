package com.ecommapp.orderservice.Dto.product;

import java.math.BigDecimal;

public record ProductResponse(
        String id,
        String name,
        BigDecimal price,
        boolean active
) {
}
