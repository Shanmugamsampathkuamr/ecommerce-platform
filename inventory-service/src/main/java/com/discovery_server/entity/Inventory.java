package com.discovery_server.entity;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "inventory",
        indexes = {
                @Index(
                        name = "idx_product_id",
                        columnList = "product_id",
                        unique = true

                )
        }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id",
            nullable = false,
            unique = true)
    private Long productId;

    @Column(name = "product_name",
            nullable = false)
    private String productName;

    @Column(name = "available_quantity",
            nullable = false)
    @Builder.Default
    private Integer availableQuantity = 0;

    @Column(name = "reserved_quantity",
            nullable = false)
    @Builder.Default
    private Integer reservedQuantity = 0;


    @Column(name = "reorder_level",
            nullable = false)
    @Builder.Default
    private Integer reorderLevel = 10;

    @Column(name = "warehouse_location")
    private String warehouseLocation;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;


    public Integer getTotalQuantity() {
        return availableQuantity + reservedQuantity;
    }


    public boolean isLowStock() {
        return availableQuantity <= reorderLevel;
    }
}