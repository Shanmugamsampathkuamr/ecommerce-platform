package com.order_service.repository;


import com.order_service.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository
        extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderId(String orderId);

    List<Order> findByCustomerEmail(
            String customerEmail);
    // Get all orders for a customer!

    List<Order> findByStatus(Order.OrderStatus status);

    List<Order> findByCustomerEmailOrderByCreatedAtDesc(
            String customerEmail);
    // Latest orders first!

    @Query("SELECT o FROM Order o " +
            "JOIN FETCH o.items " +
            "WHERE o.orderId = :orderId")
    Optional<Order> findByOrderIdWithItems(
            String orderId);
    // WHY JOIN FETCH?
    // Avoid N+1 problem!
    // Fetch order AND items in ONE query!
}
