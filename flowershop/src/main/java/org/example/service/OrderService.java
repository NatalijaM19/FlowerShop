package org.example.service;

import org.example.dto.OrderRequest;
import org.example.entity.Order;

import java.util.List;

public interface OrderService {
    Order createOrder(OrderRequest request);
    List<Order> getAllOrders();
    List<Order> getOrdersByUser(Long userId);
}
