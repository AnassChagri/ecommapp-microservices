package com.ecommapp.inventoryservice.Controller;

import com.ecommapp.inventoryservice.Dto.ApiResponse;
import com.ecommapp.inventoryservice.Dto.inventory.CreateInventoryRequest;
import com.ecommapp.inventoryservice.Dto.inventory.InventoryResponse;
import com.ecommapp.inventoryservice.Dto.stock.ReservationResponse;
import com.ecommapp.inventoryservice.Dto.stock.ReserveStockRequest;
import com.ecommapp.inventoryservice.Service.InventoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Validated
public class InventoryController {
    private final InventoryService inventoryService;

    @PostMapping
    public ResponseEntity<ApiResponse<InventoryResponse>> createInventory(@Valid @RequestBody
                                                                              CreateInventoryRequest request){

        InventoryResponse created = inventoryService.createInventory(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Inventory created successfully", created));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> getAllInventories(){
        List<InventoryResponse> inventories = inventoryService.getAllInventories();

        return ResponseEntity.ok(new ApiResponse<>(
                inventories.isEmpty() ? "No inventories found"
                        : inventories.size() == 1 ? "Inventory retrieved"
                        : inventories.size() + " inventories retrieved",
                inventories
        ));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ApiResponse<InventoryResponse>> getInventoryByProductId(@PathVariable String productId){
        InventoryResponse inventoryResponse = inventoryService.getInventoryByProductId(productId);

        return ResponseEntity.ok(new ApiResponse<>("Inventory retrieved successfully", inventoryResponse));
    }

    @GetMapping("/{productId}/availability")
    public ResponseEntity<ApiResponse<Boolean>> checkStockAvailability(
            @PathVariable String productId,
            @RequestParam @Min(value = 1, message = "Quantity must be at least 1") int quantity){

        boolean available = inventoryService.isStockAvailable(productId, quantity);

        return ResponseEntity.ok(new ApiResponse<>(
                available ? "Stock is available" : "Stock is not available",
                available
        ));
    }

    @PostMapping("/{productId}/reservations")
    public ResponseEntity<ApiResponse<ReservationResponse>> reserveStock(@PathVariable String productId,
                                                                       @Valid @RequestBody ReserveStockRequest request){

        ReservationResponse reservationResponse = inventoryService
                .reserveStock(request.orderId(), request.orderItemId(), productId, request.quantity());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Stock reserved successfully", reservationResponse));
    }

    @PostMapping("/reservations/orders/{orderId}/confirm")
    public ResponseEntity<ApiResponse<Void>> confirmOrderReservations(@PathVariable String orderId){

        inventoryService.confirmOrderReservations(orderId);

        return ResponseEntity.ok(new ApiResponse<>("Order reservations confirmed successfully", null));
    }

    @PostMapping("/reservations/orders/{orderId}/release")
    public ResponseEntity<ApiResponse<Void>> releaseOrderReservations(@PathVariable String orderId,
                                                                      @RequestParam(defaultValue = "false")
                                                                      boolean deleteReservations){

        inventoryService.releaseOrderReservation(orderId, deleteReservations);

        return ResponseEntity.ok(new ApiResponse<>("Order reservations released successfully", null));
    }
}
