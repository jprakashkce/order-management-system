package com.ordersystem.inventoryservice.inventoryservice;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ordersystem.inventoryservice.model.InventoryItem;
import com.ordersystem.inventoryservice.repository.InventoryRepository;

@Service
public class InventoryService {
	@Autowired
	private InventoryRepository inventoryRepository;

	public List<InventoryItem> getAllItems(){
		return inventoryRepository.findAll();
	}

	public InventoryItem getItemById(String id) {
		return inventoryRepository.findById(id).orElse(null);
	}

	public InventoryItem createItem(InventoryItem item) {
		return inventoryRepository.save(item);
	}

	public void deleteItem(String id) {
		inventoryRepository.deleteById(id);
	}

	public InventoryItem reduceStock(String id, int quantity) {
		InventoryItem item = inventoryRepository.findById(id).orElse(null);

		if(item == null) {
			throw new RuntimeException("Product " + id + " not found");
		}else if(quantity > item.getQuantity()) {
			throw new RuntimeException("Insufficient Quantity");
		}

		item.setQuantity(item.getQuantity() - quantity);
		return inventoryRepository.save(item);
	}

}
