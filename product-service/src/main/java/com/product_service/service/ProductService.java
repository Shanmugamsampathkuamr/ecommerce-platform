package com.product_service.service;

import com.product_service.DTO.ProductResponse;
import com.product_service.DTO.ProductRequest;
import com.product_service.exception.ProductNotFoundException;
import com.product_service.model.Product;
import com.product_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {


    private final ProductRepository productRepository;

    @Transactional
    @CacheEvict(
            value = {"products", "productsByCategory"},
            allEntries = true
    )
    public ProductResponse crateProduct(ProductRequest request) {
        log.info("Creation product: {}", request.getName());

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .category(request.getCategory())
                .stockQuantity(request.getStockQuantity())
                .imageUrl(request.getImageUrl())
                .active(true)
                .build();

        Product saved = productRepository.save(product);
        log.info("Product created: id={}", saved.getId());
        return mapToResponse(saved);

    }

    @Transactional(readOnly = true)
    @Cacheable(
            value = "products",
            key = "'all'")
    public List<ProductResponse> getAllProducts() {
        log.info("Fetching all products from DB");

        return productRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Cacheable(
            value = "product",
            key = "#id")
    public ProductResponse getProductById(Long id) {
        log.info("Fetching product id={} from DB", id);

        return productRepository
                .findByIdAndActiveTrue(id)
                .map(this::mapToResponse)
                .orElseThrow(() ->
                        new ProductNotFoundException(id));
    }

    @Transactional(readOnly = true)
    @Cacheable(
            value = "productsByCategory",
            key = "#category")
    public List<ProductResponse> getByCategory(
            String category) {
        log.info("Fetching products by category: {}",
                category);

        return productRepository
                .findByCategoryAndActiveTrue(category)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> searchByName(
            String name) {
        log.info("Searching products by name: {}", name);

        return productRepository
                .findByNameContainingIgnoreCaseAndActiveTrue(
                        name)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getByPriceRange(
            Double minPrice, Double maxPrice) {

        if (minPrice > maxPrice) {
            throw new IllegalArgumentException(
                    "Min price cannot be greater than max price!");
        }
        return productRepository
                .findByPriceRange(minPrice, maxPrice)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

    }

    @Transactional
    @Caching(

            evict = {
                    @CacheEvict(
                            value = "products",
                            allEntries = true),
                    @CacheEvict(
                            value = "productsByCategory",
                            allEntries = true)
            },
            put = {
                    @CachePut(
                            value = "product",
                            key = "#id")

            }
    )
    public ProductResponse updateProduct(
            Long id, ProductRequest request) {

        log.info("Updating product id={}", id);

        Product product = productRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(id));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCategory(request.getCategory());
        product.setStockQuantity(request.getStockQuantity());
        product.setImageUrl(request.getImageUrl());

        Product updated = productRepository.save(product);
        log.info("Product updated: id={}", id);

        return mapToResponse(updated);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "product", key = "#id"),
            @CacheEvict(value = "products", allEntries = true),
            @CacheEvict(value = "productsByCategory",
                    allEntries = true)
    })
    public void deleteProduct(Long id) {

        log.info("Deleting product id={}", id);

        Product product = productRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(id));

        product.setActive(false);
        productRepository.save(product);

        log.info("Product soft deleted: id={}", id);
    }

    private ProductResponse mapToResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .category(product.getCategory())
                .stockQuantity(product.getStockQuantity())
                .imageUrl(product.getImageUrl())
                .active(product.getActive())
                .createdAt(product.getCreationAt())
                .build();
    }

}

