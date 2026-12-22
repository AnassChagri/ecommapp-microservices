package com.ecommapp.orderservice.Client;

import com.ecommapp.orderservice.Dto.inventory.ReserveStockRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class InventoryServiceClient {

    private final RestClient inventoryRestClient;

    public InventoryServiceClient(@Qualifier("inventoryRestClient") RestClient inventoryRestClient){
        this.inventoryRestClient = inventoryRestClient;
    }

    public void reserveStock(String productId, ReserveStockRequest request){
        inventoryRestClient.post()
                .uri("/api/inventory/{productId}/reservations", productId)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    public void confirmReservation(String orderId){
        inventoryRestClient.post()
                .uri("/api/inventory/reservations/orders/{orderId}/confirm", orderId)
                .retrieve()
                .toBodilessEntity();
    }

    public void releaseReservation(String orderId, boolean deleteReservations){
        inventoryRestClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/inventory/reservations/orders/{orderId}/release")
                        .queryParam("deleteReservations", deleteReservations)
                        .build(orderId))
                .retrieve()
                .toBodilessEntity();
    }
}
