package com.product_service.controller;

import com.product_service.DTO.ProductRequest;
import com.product_service.DTO.ProductResponse;
import com.product_service.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;

    // Create product
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody ProductRequest request,
            @RequestHeader("X-Username") String username) {

        log.info("Create product request by: {}",
                username);
        ProductResponse response =
                productService.crateProduct(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get all products
    @GetMapping
    public ResponseEntity<List<ProductResponse>>
    getAllProducts() {
        return ResponseEntity.ok(
                productService.getAllProducts());
    }

    // Get product by ID
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse>
    getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(
                productService.getProductById(id));
    }

    // Get by category
    @GetMapping("/category/{category}")
    public ResponseEntity<List<ProductResponse>>
    getByCategory(@PathVariable String category) {
        return ResponseEntity.ok(
                productService.getByCategory(category));
    }

    // Search by name
    @GetMapping("/search")
    public ResponseEntity<List<ProductResponse>>
    searchByName(
            @RequestParam String name) {
        return ResponseEntity.ok(
                productService.searchByName(name));
    }

    // Get by price range
    @GetMapping("/price-range")
    public ResponseEntity<List<ProductResponse>>
    getByPriceRange(
            @RequestParam Double minPrice,
            @RequestParam Double maxPrice) {
        return ResponseEntity.ok(
                productService.getByPriceRange(
                        minPrice, maxPrice));
    }

    // Update product
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request,
            @RequestHeader("X-Username") String username) {

        log.info("Update product {} by: {}", id, username);
        return ResponseEntity.ok(
                productService.updateProduct(id, request));
    }

    // Delete product
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(
            @PathVariable Long id,
            @RequestHeader("X-Username") String username) {

        log.info("Delete product {} by: {}", id, username);
        productService.deleteProduct(id);
        return ResponseEntity.ok(
                "Product deleted successfully!");
    }
}