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
                    createInventory("6b1111791a3a6b8c6b17e9bb", 20),
                    createInventory("6b1111791a3a6b8c6b17e9bc", 15),
                    createInventory("6b1111791a3a6b8c6b17e9bd", 30),
                    createInventory("6b1111791a3a6b8c6b17e9be", 10),
                    createInventory("6b1111791a3a6b8c6b17e9bf", 8),
                    createInventory("6b1111791a3a6b8c6b17e9c0", 12),
                    createInventory("6b1111791a3a6b8c6b17e9c1", 10),
                    createInventory("6b1111791a3a6b8c6b17e9c2", 5),
                    createInventory("6b1111791a3a6b8c6b17e9c3", 7),
                    createInventory("6b1111791a3a6b8c6b17e9c4", 15),
                    createInventory("6b1111791a3a6b8c6b17e9c5", 20),
                    createInventory("6b1111791a3a6b8c6b17e9c6", 25),
                    createInventory("6b1111791a3a6b8c6b17e9c7", 30),
                    createInventory("6b1111791a3a6b8c6b17e9c8", 18)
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
