package org.example.dto;

import lombok.Data;
import org.example.entity.OrderItem;

@Data
public class OrderItemDto {
    private Long productId;
    private int quantity;
    private double price;
    private String productName; // dodato

    public static OrderItemDto fromEntity(OrderItem item) {
        OrderItemDto dto = new OrderItemDto();
        dto.setProductId(item.getId());
        dto.setQuantity(item.getQuantity());
        dto.setPrice(item.getPrice());
        dto.setProductName(item.getProduct().getName());
        return dto;
    }
}

