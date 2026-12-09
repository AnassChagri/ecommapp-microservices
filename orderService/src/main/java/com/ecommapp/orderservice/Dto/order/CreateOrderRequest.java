package com.ecommapp.orderservice.Dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CreateOrderRequest(
        @NotBlank(message = "An order must have a customer")
        String customerId,
        @NotEmpty(message = "Item(s) not added")
        List<@Valid OrderItemRequest> items
) {
}
