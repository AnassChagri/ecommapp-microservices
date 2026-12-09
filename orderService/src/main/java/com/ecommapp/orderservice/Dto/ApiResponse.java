package com.ecommapp.orderservice.Dto;

public record ApiResponse<T>(
        String message,
        T data
) {
}
