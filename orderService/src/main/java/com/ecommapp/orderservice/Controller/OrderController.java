package com.ecommapp.orderservice.Controller;

import com.ecommapp.orderservice.Dto.ApiResponse;
import com.ecommapp.orderservice.Dto.order.CreateOrderRequest;
import com.ecommapp.orderservice.Dto.order.OrderResponse;
import com.ecommapp.orderservice.Service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(@Valid @RequestBody CreateOrderRequest request){
        OrderResponse orderResponse = orderService.createOrder(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Order created successfully", orderResponse));
    }

    @PatchMapping("/{orderId}/confirm")
    public ResponseEntity<ApiResponse<OrderResponse>> confirmOrder(@PathVariable Long orderId){
        OrderResponse orderResponse = orderService.confirmOrder(orderId);

        return ResponseEntity.ok(new ApiResponse<>("Order confirmed successfully", orderResponse));
    }

    @PatchMapping("/{orderId}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(@PathVariable Long orderId){
        OrderResponse orderResponse = orderService.cancelOrder(orderId);

        return ResponseEntity.ok(new ApiResponse<>("Order cancelled successfully", orderResponse));
    }

}
