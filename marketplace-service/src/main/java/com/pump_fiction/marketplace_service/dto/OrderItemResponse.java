package com.pump_fiction.marketplace_service.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class OrderItemResponse {
    private UUID id;
    private ProductResponse product;
    private Integer quantity;
    private BigDecimal priceAtPurchase;
}
