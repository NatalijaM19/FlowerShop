package org.example.dto;

import lombok.Data;
import java.util.List;
import org.example.entity.Order;

@Data
public class OrderRequest {
    private Long userId;
    private double totalAmount;
    private Order.Status status; // ✅ koristi enum
    private String address;
    private List<OrderItemDto> items;

}