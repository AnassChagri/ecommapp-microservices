package com.ecommapp.inventoryservice;

import com.ecommapp.inventoryservice.Model.Inventory;
import com.ecommapp.inventoryservice.Repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {
    private final InventoryRepository inventoryRepository;

    @Bean
    public CommandLineRunner initInventories(){
        return args -> {
            List<Inventory> inventories = List.of(
                    createInventory("6afb9766fa79e29def3a5024", 20),
                    createInventory("6afb9766fa79e29def3a5025", 15),
                    createInventory("6afb9766fa79e29def3a5026", 30),
                    createInventory("6afb9766fa79e29def3a5027", 10),
                    createInventory("6afb9766fa79e29def3a5028", 8),
                    createInventory("6afb9766fa79e29def3a5029", 12),
                    createInventory("6afb9766fa79e29def3a502a", 10),
                    createInventory("6afb9766fa79e29def3a502b", 5),
                    createInventory("6afb9766fa79e29def3a502c", 7),
                    createInventory("6afb9766fa79e29def3a502d", 15),
                    createInventory("6afb9766fa79e29def3a502e", 20),
                    createInventory("6afb9766fa79e29def3a502f", 25),
                    createInventory("6afb9766fa79e29def3a5030", 30),
                    createInventory("6afb9766fa79e29def3a5031", 18)
            );

            for (Inventory inventory : inventories) {
                if (!inventoryRepository.existsByProductId(inventory.getProductId()))
                    inventoryRepository.save(inventory);
            }
        };
    }

    private Inventory createInventory(String productId, int availableQuantity){
        Inventory inventory = new Inventory();
        inventory.setProductId(productId);
        inventory.setAvailableQuantity(availableQuantity);
        inventory.setReservedQuantity(0);

        return inventory;
    }
}
