package com.ecommapp.orderservice.Controller;

import com.ecommapp.orderservice.Dto.ApiResponse;
import com.ecommapp.orderservice.Dto.order.OrderResponse;
import com.ecommapp.orderservice.Model.OrderStatus;
import com.ecommapp.orderservice.Service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {
    private final OrderService orderService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getAllOrders(@PageableDefault(
            size = 5, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable){

        Page<OrderResponse> orders = orderService.getAllOrders(pageable);

        return ResponseEntity.ok(new ApiResponse<>(
                orders.isEmpty() ? "No orders found"
                        : orders.getTotalElements() == 1 ? "1 order found"
                        : orders.getTotalElements() + " orders found",
                orders
        ));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long orderId){
        OrderResponse orderResponse = orderService.getOrderById(orderId);

        return ResponseEntity.ok(new ApiResponse<>("Order retrieved successfully", orderResponse));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> searchOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) String customerId,
            @PageableDefault(size = 5, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
            ){

        Page<OrderResponse> orders = orderService.searchOrders(status, customerId, pageable);

        return ResponseEntity.ok(new ApiResponse<>(
                orders.isEmpty() ? "No orders found"
                        : orders.getTotalElements() == 1 ? "1 order found"
                        : orders.getTotalElements() + " orders found",
                orders
        ));
    }
}
