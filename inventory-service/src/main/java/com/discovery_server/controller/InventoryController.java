package com.discovery_server.controller;

import com.discovery_server.dto.InventoryRequest;
import com.discovery_server.dto.InventoryResponse;
import com.discovery_server.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Slf4j
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping
    public ResponseEntity<InventoryResponse>
    addInventory(
            @Valid @RequestBody
            InventoryRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(inventoryService
                        .addInventory(request));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<InventoryResponse>
    getInventory(
            @PathVariable Long productId) {
        return ResponseEntity.ok(
                inventoryService.getInventory(productId));
    }

    @GetMapping
    public ResponseEntity<List<InventoryResponse>>
    getAllInventory() {
        return ResponseEntity.ok(
                inventoryService.getAllInventory());
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<InventoryResponse>>
    getLowStock() {
        // Admin can check low stock items!
        return ResponseEntity.ok(
                inventoryService.getLowStockItems());
    }

    @PutMapping("/{productId}/add-stock")
    public ResponseEntity<InventoryResponse>
    addStock(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {
        return ResponseEntity.ok(
                inventoryService.addStock(
                        productId, quantity));
    }
}
