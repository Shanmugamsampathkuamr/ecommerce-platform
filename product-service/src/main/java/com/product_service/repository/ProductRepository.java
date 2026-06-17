package com.product_service.repository;

import com.product_service.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository
        extends JpaRepository<Product, Long> {

    // Find all active products
    List<Product> findByActiveTrue();
    // WHY findByActiveTrue?
    // Don't show deactivated products!
    // Soft delete pattern!

    // Find by category
    List<Product> findByCategoryAndActiveTrue(
            String category);
    // WHY combined?
    // Only show active products in category!

    // Search by name containing
    List<Product> findByNameContainingIgnoreCaseAndActiveTrue(
            String name);
    // WHY IgnoreCase?
    // "rice" and "Rice" both match!
    // Better user experience!

    // Find active product by id
    Optional<Product> findByIdAndActiveTrue(Long id);

    // Check if product exists and is active
    boolean existsByIdAndActiveTrue(Long id);

    // Get products by price range
    @Query("SELECT p FROM Product p " +
            "WHERE p.active = true " +
            "AND p.price BETWEEN :minPrice AND :maxPrice")
    List<Product> findByPriceRange(
            Double minPrice, Double maxPrice);
    // WHY @Query?
    // Method name would be too long!
    // JPQL query is cleaner!
}