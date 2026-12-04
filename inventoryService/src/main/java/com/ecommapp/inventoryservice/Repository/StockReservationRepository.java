package com.ecommapp.inventoryservice.Repository;

import com.ecommapp.inventoryservice.Model.StockReservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StockReservationRepository extends JpaRepository<StockReservation, Long> {

    Optional<StockReservation> findByOrderItemId(String orderItemId);
    List<StockReservation> findByOrderId(String orderId);
}
