package com.ecommapp.orderservice.Dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiResponse<T>(
        String message,
        T data
) {
}
