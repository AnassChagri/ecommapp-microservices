package com.ecommapp.orderservice.Repository;

import com.ecommapp.orderservice.Model.Order;
import com.ecommapp.orderservice.Model.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @Query("SELECT o FROM Order o " +
            "WHERE (:status IS NULL OR o.status = :status) " +
            "AND (:customerId IS NULL OR o.customerId = :customerId)")
    Page<Order> searchOrders(@Param("status") OrderStatus status,
                             @Param("customerId") String customerId, Pageable pageable);
}
