package com.order_service.model;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "t_orders",
        indexes = {
                @Index(name = "idx_customer_email" , columnList = "customer_email"),
                @Index(name ="idx_status" , columnList = "status"),
                @Index(name = "idx_order_id",columnList = "order_id",unique = true)
        }

)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id",
            nullable = false,
            unique = true,
            length = 36
    )
    private String orderId;

    @Column(name = "customer_email")
    private String customerEmail;

    @Column(name = "customer_name",
            nullable = false
    )
    private String customerName;

    @Column(name = "total_amount",nullable = false
    )
    private Double totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;

    @Column(name = "delivery_address")
    private String deliveryAddress;

    @Column(name = "payment_id")
    private String paymentId;

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY,
            orphanRemoval = true
            // WHY orphanRemoval?
            // Remove item from list →
            // automatically delete from DB!
    )
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
        // WHY set order on item?
        // Bidirectional relationship!
        // Item knows its parent order!
    }

    public enum OrderStatus {
        PENDING,
        CONFIRMED,
        PAYMENT_FAILED,
        PROCESSING,
        SHIPPED,
        DELIVERED,
        CANCELLED
    }


}
