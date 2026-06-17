package com.order_service.controller;


import com.order_service.dto.OrderRequest;
import com.order_service.dto.OrderResponse;
import com.order_service.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/place")
    public ResponseEntity<OrderResponse> placeOrder(
            @Valid @RequestBody OrderRequest request,
            @RequestHeader("X-Username")
            String customerEmail) {
        // WHY X-Username from header?
        // API Gateway extracted username from JWT!
        // We trust this header!
        // No need to re-validate JWT here!

        log.info("Order request from: {}",
                customerEmail);

        OrderResponse response =
                orderService.placeOrder(
                        request, customerEmail);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(
            @PathVariable String orderId) {
        return ResponseEntity.ok(
                orderService.getOrder(orderId));
    }

    @GetMapping("/my-orders")
    public ResponseEntity<List<OrderResponse>>
    getMyOrders(
            @RequestHeader("X-Username")
            String customerEmail) {
        return ResponseEntity.ok(
                orderService.getMyOrders(customerEmail));
    }

    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            @PathVariable String orderId,
            @RequestHeader("X-Username")
            String customerEmail) {
        return ResponseEntity.ok(
                orderService.cancelOrder(
                        orderId, customerEmail));
    }
}
