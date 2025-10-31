package com.pump_fiction.marketplace_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CheckoutRequest {
    
    @NotEmpty(message = "Cart items are required")
    private List<CartItemRequest> items;
    
    @NotBlank(message = "Full name is required")
    private String fullName;
    
    @NotBlank(message = "Address line 1 is required")
    private String addressLine1;
    
    private String addressLine2;
    
    @NotBlank(message = "City is required")
    private String city;
    
    @NotBlank(message = "State is required")
    private String state;
    
    @NotBlank(message = "Zip code is required")
    private String zipCode;
    
    @NotBlank(message = "Country is required")
    private String country;
    
    @NotBlank(message = "Phone number is required")
    private String phoneNumber;
    
    private String notes;
}
