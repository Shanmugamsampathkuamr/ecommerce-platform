package com.discovery_server.service;


import com.discovery_server.dto.InventoryRequest;
import com.discovery_server.dto.InventoryResponse;
import com.discovery_server.entity.Inventory;
import com.discovery_server.exception.InventoryNotFoundException;
import com.discovery_server.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation
        .Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final InventoryRepository
            inventoryRepository;

    // ===== ADD INVENTORY =====

    @Transactional
    public InventoryResponse addInventory(
            InventoryRequest request) {

        log.info("Adding inventory for product: {}",
                request.getProductId());

        if (inventoryRepository.existsByProductId(
                request.getProductId())) {
            throw new IllegalArgumentException(
                    "Inventory already exists for product: "
                            + request.getProductId());
        }

        Inventory inventory = Inventory.builder()
                .productId(request.getProductId())
                .productName(request.getProductName())
                .availableQuantity(
                        request.getAvailableQuantity())
                .reorderLevel(
                        request.getReorderLevel() != null
                                ? request.getReorderLevel()
                                : 10)
                .warehouseLocation(
                        request.getWarehouseLocation())
                .build();

        Inventory saved =
                inventoryRepository.save(inventory);

        log.info("Inventory added: productId={}",
                saved.getProductId());

        return mapToResponse(saved);
    }

    // ===== GET INVENTORY =====
    @Transactional(readOnly = true)
    public InventoryResponse getInventory(
            Long productId) {

        return inventoryRepository
                .findByProductId(productId)
                .map(this::mapToResponse)
                .orElseThrow(() ->
                        new InventoryNotFoundException(
                                productId));
    }

    // ===== GET ALL INVENTORY =====
    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllInventory() {

        return inventoryRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ===== GET LOW STOCK =====
    @Transactional(readOnly = true)
    public List<InventoryResponse> getLowStockItems() {
        // WHY separate method?
        // Admin dashboard shows low stock!
        // Alert admin to reorder!

        return inventoryRepository
                .findLowStockItems()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }


    // ===== REDUCE STOCK (Called by Kafka Consumer!) =====
    @Async("inventoryTaskExecutor")
    @Transactional
    public CompletableFuture<Void> reduceStock(
            Long productId,
            Integer quantity,
            String orderId) {

        log.info(" [Thread:{}] Reducing stock: productId={}, " +
                        "quantity={}, orderId={}",
                Thread.currentThread().getName(),
                productId, quantity, orderId);

        try {

            int updated = inventoryRepository.reduceStock(
                    productId, quantity);
            // WHY atomic SQL update?
            // Thread safe!
            // Check AND reduce in one SQL!
            // No race condition!

            if (updated == 0) {
                // 0 rows updated = insufficient stock!
                log.error("Insufficient stock! " +
                                "productId={}, required={}",
                        productId, quantity);
                CompletableFuture<Void> failedFuture =
                        new CompletableFuture<>();
                failedFuture.completeExceptionally(
                        new IllegalStateException(
                                "Insufficient stock for product: "
                                        + productId));
                return failedFuture;
            }

            // Check low stock after reduction!
            Inventory inventory = inventoryRepository
                    .findByProductId(productId)
                    .orElseThrow();

            if (inventory.isLowStock()) {
                log.warn("⚠️ LOW STOCK ALERT! " +
                                "productId={}, available={}",
                        productId,
                        inventory.getAvailableQuantity());
                // In real project →
                // publish low stock event!
                // Alert admin via email/Slack!
            }

            log.info("Stock reduced successfully: " +
                    "productId={}", productId);

            return CompletableFuture.completedFuture(null);
        }catch (Exception e){
            log.error("❌ Unexpected error reducing " +
                            "stock for productId={}: {}",
                    productId, e.getMessage());

            CompletableFuture<Void> failedFuture =
                    new CompletableFuture<>();
            failedFuture.completeExceptionally(e);
            return failedFuture;
        }

    }

    // ===== ADD STOCK =====
    @Transactional
    public InventoryResponse addStock(
            Long productId, Integer quantity) {

        log.info("Adding stock: productId={}, " +
                "quantity={}", productId, quantity);

        int updated = inventoryRepository
                .addStock(productId, quantity);

        if (updated == 0) {
            throw new InventoryNotFoundException(
                    productId);
        }

        return getInventory(productId);
    }

    // ===== RESTORE STOCK (On Order Cancel!) =====
    @Transactional
    public void restoreStock(
            Long productId,
            Integer quantity,
            String orderId) {

        log.info("Restoring stock: productId={}, " +
                        "quantity={}, orderId={}",
                productId, quantity, orderId);

        int updated = inventoryRepository
                .addStock(productId, quantity);

        if (updated == 0) {
            log.error("Failed to restore stock! " +
                    "productId={}", productId);
        } else {
            log.info("Stock restored: productId={}",
                    productId);
        }
    }

    // ===== MAPPER =====
    private InventoryResponse mapToResponse(
            Inventory inventory) {

        return InventoryResponse.builder()
                .id(inventory.getId())
                .productId(inventory.getProductId())
                .productName(
                        inventory.getProductName())
                .availableQuantity(
                        inventory.getAvailableQuantity())
                .reservedQuantity(
                        inventory.getReservedQuantity())
                .totalQuantity(
                        inventory.getTotalQuantity())
                .reorderLevel(
                        inventory.getReorderLevel())
                .lowStock(inventory.isLowStock())
                .warehouseLocation(
                        inventory.getWarehouseLocation())
                .updatedAt(inventory.getUpdatedAt())
                .build();
    }
}