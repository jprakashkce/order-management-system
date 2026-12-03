package com.ordersystem.orderservice.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.ordersystem.orderservice.client.InventoryClient;
import com.ordersystem.orderservice.exception.BusinessException;
import com.ordersystem.orderservice.model.InventoryItemDTO;
import com.ordersystem.orderservice.model.Order;
import com.ordersystem.orderservice.repository.OrderRepository;

@Service
public class OrderService {
	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private InventoryClient inventoryClient;

	public List<Order> getAllOrders(){
		return orderRepository.findAll();
	}

	public Order getOrderById(Long id) {
		return orderRepository.findById(id).orElse(null);
	}

	public Order createOrder(Order order) {
		InventoryItemDTO item = inventoryClient.getItemById(order.getProductId());
		if(item == null) {
			throw new BusinessException("Product Not found: "+order.getProductId(), HttpStatus.NOT_FOUND);
		}else if(item.getQuantity() < order.getQuantity()) {
			throw new BusinessException("Insufficient inventory for product: "+order.getProductId(), HttpStatus.CONFLICT);
		}
		System.out.println("Inventory Item: " + item.getProduct()+ ", Quantity: " + item.getQuantity());

		InventoryItemDTO updatedItem = inventoryClient.reduceStock(order.getProductId(), order.getQuantity());
		System.out.println("Updated Inventory Item: " + updatedItem.getProduct() + ", Quantity: " + updatedItem.getQuantity());

		return  orderRepository.save(order);
	}

	public void deleteOrder(Long id) {
		orderRepository.deleteById(id);
	}
}
