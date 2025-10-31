package com.pump_fiction.marketplace_service.service;

import com.pump_fiction.marketplace_service.dto.*;
import com.pump_fiction.marketplace_service.entity.Product;
import com.pump_fiction.marketplace_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {
    
    private final ProductRepository productRepository;
    
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Product product = new Product();
        product.setName(request.getName());
        product.setCategory(request.getCategory());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setImageUrl(request.getImageUrl());
        product.setAvailable(true);
        
        Product saved = productRepository.save(product);
        return toResponse(saved);
    }
    
    @Transactional(readOnly = true)
    public PagedResponse<ProductResponse> getProducts(
            String query,
            String category,
            String sort,
            int page,
            int size
    ) {
        // Build sort
        Sort sortObj = buildSort(sort);
        Pageable pageable = PageRequest.of(page, size, sortObj);
        
        // Execute query based on filters
        Page<Product> productPage;
        
        if (query != null && !query.isEmpty() && category != null && !category.isEmpty()) {
            // Search with category filter
            productPage = productRepository.searchProductsByCategory(query, category, pageable);
        } else if (query != null && !query.isEmpty()) {
            // Search only
            productPage = productRepository.searchProducts(query, pageable);
        } else if (category != null && !category.isEmpty()) {
            // Category filter only
            productPage = productRepository.findByAvailableTrueAndCategory(category, pageable);
        } else {
            // No filters
            productPage = productRepository.findByAvailableTrue(pageable);
        }
        
        List<ProductResponse> content = productPage.getContent().stream()
            .map(this::toResponse)
            .toList();
        
        return new PagedResponse<>(
            content,
            productPage.getTotalElements(),
            productPage.getTotalPages(),
            productPage.getNumber(),
            productPage.getSize()
        );
    }
    
    @Transactional(readOnly = true)
    public ProductResponse getProductById(UUID productId) {
        Product product = productRepository.findByIdAndAvailableTrue(productId)
            .orElseThrow(() -> new RuntimeException("Product not found"));
        return toResponse(product);
    }
    
    @Transactional(readOnly = true)
    public List<String> getCategories() {
        return productRepository.findDistinctCategories();
    }
    
    @Transactional
    public ProductResponse updateProduct(UUID productId, ProductUpdateRequest request) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new RuntimeException("Product not found"));
        
        if (request.getName() != null) {
            product.setName(request.getName());
        }
        if (request.getCategory() != null) {
            product.setCategory(request.getCategory());
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }
        if (request.getPrice() != null) {
            product.setPrice(request.getPrice());
        }
        if (request.getImageUrl() != null) {
            product.setImageUrl(request.getImageUrl());
        }
        if (request.getAvailable() != null) {
            product.setAvailable(request.getAvailable());
        }
        
        Product updated = productRepository.save(product);
        return toResponse(updated);
    }
    
    @Transactional
    public void deleteProduct(UUID productId) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new RuntimeException("Product not found"));
        // Soft delete
        product.setAvailable(false);
        productRepository.save(product);
    }
    
    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getCategory(),
            product.getDescription(),
            product.getPrice(),
            product.getImageUrl(),
            product.getAvailable(),
            product.getCreatedAt(),
            product.getUpdatedAt()
        );
    }
    
    public ProductResponse mapToResponse(Product product) {
        return toResponse(product);
    }
    
    private Sort buildSort(String sortParam) {
        if (sortParam == null || sortParam.isEmpty()) {
            return Sort.by("createdAt").descending(); // default: newest first
        }
        
        return switch (sortParam.toLowerCase()) {
            case "name" -> Sort.by("name").ascending();
            case "price_asc" -> Sort.by("price").ascending();
            case "price_desc" -> Sort.by("price").descending();
            case "newest" -> Sort.by("createdAt").descending();
            default -> Sort.by("createdAt").descending();
        };
    }
}
