package com.ecommapp.inventoryservice.Service;

import com.ecommapp.inventoryservice.Dto.inventory.CreateInventoryRequest;
import com.ecommapp.inventoryservice.Dto.inventory.InventoryResponse;
import com.ecommapp.inventoryservice.Dto.stock.ReservationResponse;
import com.ecommapp.inventoryservice.Model.Inventory;
import com.ecommapp.inventoryservice.Model.ReservationStatus;
import com.ecommapp.inventoryservice.Model.StockReservation;
import com.ecommapp.inventoryservice.Repository.InventoryRepository;
import com.ecommapp.inventoryservice.Repository.StockReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final StockReservationRepository stockReservationRepository;

    @Transactional
    public InventoryResponse createInventory(CreateInventoryRequest request){

        if (inventoryRepository.existsByProductId(request.productId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Inventory already exists for this product");

        Inventory inventory = new Inventory();
        inventory.setProductId(request.productId());
        inventory.setAvailableQuantity(request.availableQuantity());
        inventory.setReservedQuantity(0);

        return mapToInventoryResponse(inventoryRepository.save(inventory));
    }

    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllInventories(){
        return inventoryRepository.findAll()
                .stream()
                .map(this::mapToInventoryResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public InventoryResponse getInventoryByProductId(String productId){

        Inventory inventory = findByProductIdOrThrow(productId);

        return mapToInventoryResponse(inventory);
    }

    @Transactional(readOnly = true)
    public boolean isStockAvailable(String productId, int quantity){

        validateQuantity(quantity);

        Inventory inventory = findByProductIdOrThrow(productId);

        return inventory.getAvailableQuantity() >= quantity;
    }

    @Transactional
    public ReservationResponse reserveStock(String orderId, String orderItemId, String productId, int quantity){

        validateQuantity(quantity);

        if (stockReservationRepository.findByOrderItemId(orderItemId).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Reservation already exists for this order item");

        Inventory inventory = findByProductIdOrThrow(productId);

        if (inventory.getAvailableQuantity() < quantity)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient stock available");

        inventory.setAvailableQuantity(inventory.getAvailableQuantity() - quantity);

        inventory.setReservedQuantity(inventory.getReservedQuantity() + quantity);

        StockReservation reservation = new StockReservation();
        reservation.setOrderId(orderId);
        reservation.setOrderItemId(orderItemId);
        reservation.setProductId(productId);
        reservation.setQuantity(quantity);
        reservation.setStatus(ReservationStatus.RESERVED);

        StockReservation savedReservation = stockReservationRepository.save(reservation);

        return mapToReservationResponse(savedReservation);
    }

    @Transactional
    public void confirmOrderReservations(String orderId){
        Map<String, Integer> quantitiesByProduct = new HashMap<>();
        Map<String, Inventory> inventories = new HashMap<>();

        List<StockReservation> reservations = getValidatedReservations(orderId, quantitiesByProduct, inventories);

        for (Map.Entry<String, Integer> entry : quantitiesByProduct.entrySet()){
            Inventory inventory = inventories.get(entry.getKey());

            inventory.setReservedQuantity(inventory.getReservedQuantity() - entry.getValue());
        }

        for (StockReservation reservation : reservations){
            reservation.setStatus(ReservationStatus.CONFIRMED);
        }
    }

    @Transactional
    public void releaseOrderReservation(String orderId, boolean deleteReservations){
        List<StockReservation> reservations = stockReservationRepository.findByOrderId(orderId);

        if (reservations.isEmpty()){
            if (deleteReservations)
                return;

            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No reservations found for this order : " +orderId);
        }

        Map<String, Integer> quantitiesByProduct = new HashMap<>();
        Map<String, Inventory> inventories = new HashMap<>();

        getValidatedReservations(orderId, quantitiesByProduct, inventories);

        for (Map.Entry<String, Integer> entry : quantitiesByProduct.entrySet()){
            Inventory inventory = inventories.get(entry.getKey());

            inventory.setReservedQuantity(inventory.getReservedQuantity() - entry.getValue());

            inventory.setAvailableQuantity(inventory.getAvailableQuantity() + entry.getValue());
        }

        if (deleteReservations)
            stockReservationRepository.deleteAll(reservations);
        else
            reservations.forEach(reservation -> reservation.setStatus(ReservationStatus.RELEASED));

    }

    private Inventory findByProductIdOrThrow(String productId){
        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Inventory not found for product with ID : " + productId));
    }

    private void validateQuantity(int quantity){
        if (quantity <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be greater than 0");
    }

    private List<StockReservation> getValidatedReservations(
            String orderId, Map<String, Integer> quantitiesByProduct, Map<String, Inventory> inventories
    ){

        List<StockReservation> reservations = stockReservationRepository.findByOrderId(orderId);

        if (reservations.isEmpty())
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No reservations found for this order");

        for (StockReservation reservation : reservations) {
            if (reservation.getStatus() != ReservationStatus.RESERVED)
                throw new ResponseStatusException(HttpStatus.CONFLICT, "All reservations must have RESERVED status");
        }

        quantitiesByProduct.putAll(
                reservations.stream()
                        .collect(Collectors.groupingBy(
                                StockReservation::getProductId,
                                Collectors.summingInt(StockReservation::getQuantity)
                        ))
        );

        for (Map.Entry<String, Integer> entry : quantitiesByProduct.entrySet()){
            Inventory inventory = findByProductIdOrThrow(entry.getKey());

            if (inventory.getReservedQuantity() < entry.getValue())
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Inconsistent reserved stock quantity");

            inventories.put(entry.getKey(), inventory);
        }

        return reservations;
    }

    private InventoryResponse mapToInventoryResponse(Inventory inventory){
        return new InventoryResponse(
                inventory.getId(),
                inventory.getProductId(),
                inventory.getAvailableQuantity(),
                inventory.getReservedQuantity(),
                inventory.getCreatedAt(),
                inventory.getUpdatedAt()
        );
    }

    private ReservationResponse mapToReservationResponse(StockReservation reservation){
        return new ReservationResponse(
                reservation.getId(),
                reservation.getOrderId(),
                reservation.getOrderItemId(),
                reservation.getProductId(),
                reservation.getQuantity(),
                reservation.getStatus(),
                reservation.getCreatedAt()
        );
    }
}
