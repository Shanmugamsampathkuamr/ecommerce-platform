package com.discovery_server.exception;

public class InventoryNotFoundException
        extends RuntimeException {

    public InventoryNotFoundException(Long productId) {
        super("Inventory not found for product: "
                + productId);
    }

    public InventoryNotFoundException(String message) {
        super(message);
    }
}