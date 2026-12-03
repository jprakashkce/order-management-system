package com.ordersystem.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ordersystem.orderservice.model.InventoryItemDTO;

@FeignClient(name = "inventory-service")
public interface InventoryClient {

	@GetMapping("api/inventory/{id}")
	InventoryItemDTO getItemById(@PathVariable String id);

	@PutMapping("api/inventory/{id}/reduceStock")
	InventoryItemDTO reduceStock(@PathVariable String id, @RequestParam int quantity);
}
