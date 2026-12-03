package com.ordersystem.inventoryservice.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.ordersystem.inventoryservice.inventoryservice.InventoryService;
import com.ordersystem.inventoryservice.model.InventoryItem;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
	@Autowired
    private InventoryService inventoryService;

    @GetMapping
    public List<InventoryItem> getAllItems() {
        return inventoryService.getAllItems();
    }

    @GetMapping("/{id}")
    public InventoryItem getItemById(@PathVariable String id) {
        return inventoryService.getItemById(id);
    }

    @PostMapping
    public InventoryItem createItem(@RequestBody InventoryItem item) {
        return inventoryService.createItem(item);
    }

    @DeleteMapping("/{id}")
    public void deleteItem(@PathVariable String id) {
        inventoryService.deleteItem(id);
    }

    @PutMapping("/{id}/reduceStock")
    public InventoryItem reduceStock(@PathVariable String id, @RequestParam int quantity) {
		return inventoryService.reduceStock(id, quantity);
	}
}
