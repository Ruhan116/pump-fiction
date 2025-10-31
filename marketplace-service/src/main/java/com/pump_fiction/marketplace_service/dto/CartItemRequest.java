package com.pump_fiction.marketplace_service.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class CartItemRequest {
    private UUID productId;
    private Integer quantity;
}
