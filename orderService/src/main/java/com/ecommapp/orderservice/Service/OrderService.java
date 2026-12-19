package com.ecommapp.orderservice.Service;

import com.ecommapp.orderservice.Client.InventoryServiceClient;
import com.ecommapp.orderservice.Client.ProductServiceClient;
import com.ecommapp.orderservice.Dto.inventory.ReserveStockRequest;
import com.ecommapp.orderservice.Dto.order.CreateOrderRequest;
import com.ecommapp.orderservice.Dto.order.OrderItemRequest;
import com.ecommapp.orderservice.Dto.order.OrderItemResponse;
import com.ecommapp.orderservice.Dto.order.OrderResponse;
import com.ecommapp.orderservice.Dto.product.ProductResponse;
import com.ecommapp.orderservice.Model.Order;
import com.ecommapp.orderservice.Model.OrderItem;
import com.ecommapp.orderservice.Model.OrderStatus;
import com.ecommapp.orderservice.Repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductServiceClient productServiceClient;
    private final InventoryServiceClient inventoryServiceClient;

    private static final int MAX_PAGE_SIZE = 10;
    private static final Set<String> ALLOWED_SORT_FIELD = Set.of("id", "createdAt", "totalAmount");

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request){

        if (request.items() == null || request.items().isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An order must contain at least one item");

        Order order = new Order();
        order.setCustomerId(request.customerId());
        order.setStatus(OrderStatus.PENDING);
        order.setTotalAmount(BigDecimal.ZERO);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.items()){

            if (itemRequest.quantity() == null || itemRequest.quantity() <= 0)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be greater than 0");

            ProductResponse product = productServiceClient.getProductById(itemRequest.productId());

            if (!product.active())
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Product " + product.id() + " is not available");

            BigDecimal subtotal = product.price().multiply(BigDecimal.valueOf(itemRequest.quantity()));

            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.id());
            orderItem.setProductName(product.name());
            orderItem.setUnitPrice(product.price());
            orderItem.setQuantity(itemRequest.quantity());
            orderItem.setSubtotal(subtotal);

            order.addItem(orderItem);

            totalAmount = totalAmount.add(subtotal);
        }

        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.saveAndFlush(order);

        try {
            for (OrderItem item : savedOrder.getItems()){
                ReserveStockRequest reserveStockRequest = new ReserveStockRequest(
                        savedOrder.getId().toString(),
                        item.getId().toString(),
                        item.getQuantity()
                );

                inventoryServiceClient.reserveStock(item.getProductId(), reserveStockRequest);
            }
        } catch (RuntimeException exception){
            try {
                inventoryServiceClient.releaseReservation(savedOrder.getId().toString(), true);

            } catch (RuntimeException releaseException){
                exception.addSuppressed(releaseException);

            }
            throw exception;
        }

        return toResponse(savedOrder);
    }

    @Transactional
    public OrderResponse confirmOrder(Long orderId){
        Order order = getOrderOrThrow(orderId);

        if (order.getStatus() != OrderStatus.PENDING)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order already confirmed or cancelled");

        inventoryServiceClient.confirmReservation(orderId.toString());

        order.setStatus(OrderStatus.CONFIRMED);

        return toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse cancelOrder(Long orderId){
        Order order = getOrderOrThrow(orderId);

        if (order.getStatus() != OrderStatus.PENDING)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order already cancelled or confirmed");

        inventoryServiceClient.releaseReservation(orderId.toString(), false);

        order.setStatus(OrderStatus.CANCELLED);

        return toResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(Pageable pageable){

        validatePageable(pageable);

        return orderRepository
                .findAll(pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId){
        Order order = getOrderOrThrow(orderId);

        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> searchOrders(OrderStatus status, String customerId, Pageable pageable){

        validatePageable(pageable);

        return orderRepository.searchOrders(status, customerId, pageable)
                .map(this::toResponse);
    }

    private Order getOrderOrThrow(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found with ID : " + orderId));
    }

    private void validatePageable(Pageable pageable){

        if (pageable.getPageSize() > MAX_PAGE_SIZE)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page size cannot exceed " + MAX_PAGE_SIZE);

        boolean invalidSort = pageable.getSort()
                .stream()
                .anyMatch(order -> !ALLOWED_SORT_FIELD.contains(order.getProperty()));

        if (invalidSort)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sorting field");
    }

    private OrderResponse toResponse(Order order){
        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        item.getProductId(),
                        item.getProductName(),
                        item.getUnitPrice(),
                        item.getQuantity(),
                        item.getSubtotal()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getTotalAmount(),
                order.getStatus(),
                items,
                order.getCreatedAt()
        );
    }
}
