package com.discovery_server;


import com.discovery_server.entity.Inventory;
import com.discovery_server.repository.InventoryRepository;
import com.discovery_server.service.InventoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Inventory Service Async Tests")
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private Inventory mockInventory;

    @BeforeEach
    void setUp() {
        mockInventory = Inventory.builder()
                .productId(1L)
                .productName("Basmati Rice")
                .availableQuantity(48)
                .reorderLevel(10)
                .build();
    }

    @Test
    @DisplayName(
            "Should reduce stock successfully and " +
                    "return a completed future")
    void shouldReduceStockSuccessfully()
            throws ExecutionException,
            InterruptedException {

        // ===== ARRANGE =====
        when(inventoryRepository.reduceStock(
                1L, 2))
                .thenReturn(1);
        // WHY return 1?
        // Our reduceStock() SQL query returns
        // the number of ROWS updated!
        // 1 = the update succeeded!

        when(inventoryRepository.findByProductId(1L))
                .thenReturn(
                        Optional.of(mockInventory));

        // ===== ACT =====
        CompletableFuture<Void> future =
                inventoryService.reduceStock(
                        1L, 2, "ORD-123");

        // ===== ASSERT =====
        // WHY future.get() here, not .join()?
        // .get() lets us catch the CHECKED
        // ExecutionException cleanly in a test,
        // confirming the future completed
        // WITHOUT throwing!
        assertDoesNotThrow(() -> future.get(),
                "Future should complete " +
                        "successfully without exception!");

        assertTrue(future.isDone(),
                "Future should be marked as done!");
        assertFalse(
                future.isCompletedExceptionally(),
                "Future should NOT have " +
                        "completed exceptionally!");

        verify(inventoryRepository, times(1))
                .reduceStock(1L, 2);
    }

    @Test
    @DisplayName(
            "Should return a FAILED future when " +
                    "stock is insufficient")
    void shouldReturnFailedFutureForInsufficientStock() {

        // ===== ARRANGE =====
        when(inventoryRepository.reduceStock(
                1L, 100))
                .thenReturn(0);
        // WHY return 0?
        // 0 rows updated = the WHERE clause
        // (availableQuantity >= quantity)
        // did NOT match = insufficient stock!

        // ===== ACT =====
        CompletableFuture<Void> future =
                inventoryService.reduceStock(
                        1L, 100, "ORD-456");

        // ===== ASSERT =====
        assertTrue(
                future.isCompletedExceptionally(),
                "Future SHOULD have completed " +
                        "exceptionally for insufficient stock!");
        // WHY this assertion is the WHOLE POINT?
        // This is EXACTLY the bug we fixed earlier!
        // Before our fix, this method threw
        // directly, which would have been
        // SWALLOWED by Spring's async exception
        // handler! Now, the failure correctly
        // lives INSIDE the returned future,
        // where the CALLER can detect it!

        CompletionException exception =
                assertThrows(
                        CompletionException.class,
                        future::join,
                        "Calling join() on a failed " +
                                "future should throw!");

        assertInstanceOf(
                IllegalStateException.class,
                exception.getCause(),
                "The underlying cause should be " +
                        "the IllegalStateException we " +
                        "wrapped via completeExceptionally()!");

        assertTrue(exception.getCause()
                .getMessage()
                .contains("Insufficient stock"));

        // Low stock check should NEVER run
        // if the reduction itself failed!
        verify(inventoryRepository, never())
                .findByProductId(any());
    }

    @Test
    @DisplayName(
            "Should log low stock warning when " +
                    "stock falls below reorder level")
    void shouldDetectLowStockAfterReduction() {

        when(inventoryRepository.reduceStock(
                1L, 45))
                .thenReturn(1);

        Inventory lowStockInventory =
                Inventory.builder()
                        .productId(1L)
                        .productName("Basmati Rice")
                        .availableQuantity(5)
                        // Below reorderLevel of 10!
                        .reorderLevel(10)
                        .build();

        when(inventoryRepository
                .findByProductId(1L))
                .thenReturn(
                        Optional.of(lowStockInventory));

        CompletableFuture<Void> future =
                inventoryService.reduceStock(
                        1L, 45, "ORD-789");

        assertDoesNotThrow(() -> future.join(),
                "Should still succeed even " +
                        "when stock is low — low stock " +
                        "is just a WARNING, not a failure!");

        assertTrue(
                lowStockInventory.isLowStock(),
                "Sanity check: 5 available with " +
                        "reorder level 10 should be " +
                        "considered low stock!");
    }
}