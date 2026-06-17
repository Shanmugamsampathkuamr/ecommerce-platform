package com.order_service.model;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "order_items")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id",
            nullable = false)
    @ToString.Exclude
    // WHY @ToString.Exclude?
    // Prevent circular reference in toString!
    // Order → items → order → items → infinite loop! 😱
    private Order order;

    @Column(name = "product_id",
            nullable = false)
    private Long productId;

    @Column(name = "product_name",
            nullable = false)
    private String productName;
    // WHY store product name?
    // Product name might change later!
    // Order history should show original name!

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "unit_price",
            nullable = false)
    private Double unitPrice;
    // WHY store unit price?
    // Price might change later!
    // Order should show price at time of purchase!

    @Column(name = "total_price",
            nullable = false)
    private Double totalPrice;
    // totalPrice = quantity * unitPrice
}
