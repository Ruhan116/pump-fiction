package com.pump_fiction.marketplace_service.dto;

import com.pump_fiction.marketplace_service.entity.Order;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class OrderResponse {
    private UUID id;
    private UUID userId;
    private List<OrderItemResponse> items;
    private BigDecimal subtotal;
    private BigDecimal tax;
    private BigDecimal total;
    private Order.OrderStatus status;
    private String paymentMethod;
    
    // Shipping Address
    private String fullName;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    private String phoneNumber;
    private String notes;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
