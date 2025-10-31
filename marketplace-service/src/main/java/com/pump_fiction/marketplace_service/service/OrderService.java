package com.pump_fiction.marketplace_service.service;

import com.pump_fiction.marketplace_service.dto.*;
import com.pump_fiction.marketplace_service.entity.Order;
import com.pump_fiction.marketplace_service.entity.OrderItem;
import com.pump_fiction.marketplace_service.entity.Product;
import com.pump_fiction.marketplace_service.repository.OrderRepository;
import com.pump_fiction.marketplace_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;
    
    private static final BigDecimal TAX_RATE = new BigDecimal("0.10"); // 10% tax
    
    @Transactional
    public OrderResponse createOrder(UUID userId, CheckoutRequest request) {
        // Validate all products exist and are available
        List<OrderItem> orderItems = request.getItems().stream()
                .map(item -> {
                    Product product = productRepository.findById(item.getProductId())
                            .orElseThrow(() -> new RuntimeException("Product not found: " + item.getProductId()));
                    
                    if (!product.getAvailable()) {
                        throw new RuntimeException("Product not available: " + product.getName());
                    }
                    
                    OrderItem orderItem = new OrderItem();
                    orderItem.setProduct(product);
                    orderItem.setQuantity(item.getQuantity());
                    orderItem.setPriceAtPurchase(product.getPrice());
                    
                    return orderItem;
                })
                .collect(Collectors.toList());
        
        // Calculate totals
        BigDecimal subtotal = orderItems.stream()
                .map(item -> item.getPriceAtPurchase().multiply(new BigDecimal(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(tax);
        
        // Create order
        Order order = new Order();
        order.setUserId(userId);
        order.setSubtotal(subtotal);
        order.setTax(tax);
        order.setTotal(total);
        order.setStatus(Order.OrderStatus.PENDING);
        order.setPaymentMethod("COD");
        
        // Set shipping address
        order.setFullName(request.getFullName());
        order.setAddressLine1(request.getAddressLine1());
        order.setAddressLine2(request.getAddressLine2());
        order.setCity(request.getCity());
        order.setState(request.getState());
        order.setZipCode(request.getZipCode());
        order.setCountry(request.getCountry());
        order.setPhoneNumber(request.getPhoneNumber());
        order.setNotes(request.getNotes());
        
        // Save order first to get ID
        order = orderRepository.save(order);
        
        // Set order reference in items and add to order
        for (OrderItem item : orderItems) {
            item.setOrder(order);
        }
        order.setItems(orderItems);
        
        // Save again with items
        order = orderRepository.save(order);
        
        return mapToResponse(order);
    }
    
    public List<OrderResponse> getUserOrders(UUID userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public OrderResponse getOrderById(UUID orderId, UUID userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized access to order");
        }
        
        return mapToResponse(order);
    }
    
    private OrderResponse mapToResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setUserId(order.getUserId());
        response.setSubtotal(order.getSubtotal());
        response.setTax(order.getTax());
        response.setTotal(order.getTotal());
        response.setStatus(order.getStatus());
        response.setPaymentMethod(order.getPaymentMethod());
        response.setFullName(order.getFullName());
        response.setAddressLine1(order.getAddressLine1());
        response.setAddressLine2(order.getAddressLine2());
        response.setCity(order.getCity());
        response.setState(order.getState());
        response.setZipCode(order.getZipCode());
        response.setCountry(order.getCountry());
        response.setPhoneNumber(order.getPhoneNumber());
        response.setNotes(order.getNotes());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        
        List<OrderItemResponse> items = order.getItems().stream()
                .map(this::mapItemToResponse)
                .collect(Collectors.toList());
        response.setItems(items);
        
        return response;
    }
    
    private OrderItemResponse mapItemToResponse(OrderItem item) {
        OrderItemResponse response = new OrderItemResponse();
        response.setId(item.getId());
        response.setQuantity(item.getQuantity());
        response.setPriceAtPurchase(item.getPriceAtPurchase());
        response.setProduct(productService.mapToResponse(item.getProduct()));
        return response;
    }
}
