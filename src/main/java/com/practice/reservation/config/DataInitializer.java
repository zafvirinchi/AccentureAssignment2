package com.practice.reservation.config;

import com.practice.reservation.domain.entity.Inventory;
import com.practice.reservation.repository.InventoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedInventory(InventoryRepository inventoryRepository) {
        return args -> {
            if (inventoryRepository.findBySku("ABC").isEmpty()) {
                Inventory inventory = new Inventory();
                inventory.setSku("ABC");
                inventory.setAvailableQuantity(10);
                inventoryRepository.save(inventory);
            }
        };
    }
}
