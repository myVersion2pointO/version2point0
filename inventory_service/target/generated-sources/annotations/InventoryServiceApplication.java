package com.inventoryService;

import com.inventoryService.model.Inventory;
import com.inventoryService.repository.InventoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication

public class InventoryServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventoryServiceApplication.class, args);
	}

	@Bean
        public CommandLineRunner loadData(InventoryRepository inventoryRepository) {
		return args -> {
			Inventory inventory = new Inventory();
			inventory.setSkuCode("watch");
			inventory.setQuantity(100);


			Inventory inventoryNew = new Inventory();
			inventoryNew.setSkuCode("watchV1");
			inventoryNew.setQuantity(0);

			inventoryRepository.save(inventory);
			inventoryRepository.save(inventoryNew);

		};
	}
}
