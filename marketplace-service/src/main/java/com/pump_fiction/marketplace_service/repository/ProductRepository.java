package com.pump_fiction.marketplace_service.repository;

import com.pump_fiction.marketplace_service.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {
    
    // Find available products only
    Page<Product> findByAvailableTrue(Pageable pageable);
    
    // Find by category (available only)
    Page<Product> findByAvailableTrueAndCategory(String category, Pageable pageable);
    
    // Search by name or description (available only)
    @Query("SELECT p FROM Product p WHERE p.available = true AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Product> searchProducts(@Param("query") String query, Pageable pageable);
    
    // Search by name/description AND category
    @Query("SELECT p FROM Product p WHERE p.available = true AND p.category = :category AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Product> searchProductsByCategory(@Param("query") String query, 
                                          @Param("category") String category, 
                                          Pageable pageable);
    
    // Find by ID (available only)
    Optional<Product> findByIdAndAvailableTrue(UUID id);
    
    // Get distinct categories
    @Query("SELECT DISTINCT p.category FROM Product p WHERE p.available = true ORDER BY p.category")
    List<String> findDistinctCategories();
}
