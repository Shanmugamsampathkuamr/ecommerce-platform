package com.discovery_server.repository;

import com.discovery_server.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository
        extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProductId(
            Long productId);

    boolean existsByProductId(Long productId);

    // Get all low stock items
    @Query("SELECT i FROM Inventory i " +
            "WHERE i.availableQuantity " +
            "<= i.reorderLevel")
    List<Inventory> findLowStockItems();
    // WHY @Query here?
    // Compare two columns in same table!
    // Method name would be too complex!

    // Reduce stock atomically!
    @Modifying
    @Query("UPDATE Inventory i " +
            "SET i.availableQuantity = " +
            "i.availableQuantity - :quantity " +
            "WHERE i.productId = :productId " +
            "AND i.availableQuantity >= :quantity")
    int reduceStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
    // WHY @Modifying?
    // UPDATE query needs this annotation!
    // Returns count of affected rows!
    // WHY atomic reduce?
    // Check and reduce in ONE SQL query!
    // Thread safe! No race condition!
    // Without this:
    //   Thread 1 reads stock = 5
    //   Thread 2 reads stock = 5
    //   Both reduce → stock = 3 (wrong! should be 1!)
    // With this:
    //   SQL handles it atomically!

    // Add stock
    @Modifying
    @Query("UPDATE Inventory i " +
            "SET i.availableQuantity = " +
            "i.availableQuantity + :quantity " +
            "WHERE i.productId = :productId")
    int addStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
}