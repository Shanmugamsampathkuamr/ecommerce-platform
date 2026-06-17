package com.order_service.service;

import com.order_service.Event.OrderEvent;
import com.order_service.Event.OrderItemEvent;
import com.order_service.client.PaymentClient;
import com.order_service.client.ProductClient;
import com.order_service.dto.*;
import com.order_service.exception.OrderNotFoundException;
import com.order_service.model.Order;
import com.order_service.model.OrderItem;
import com.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final PaymentClient paymentClient;
    private final KafkaTemplate<String, OrderEvent>
            kafkaTemplate;

    private static final String ORDER_PLACED_TOPIC
            = "order.placed";
    private static final String ORDER_CANCELLED_TOPIC
            = "order.cancelled";

    // ===== PLACE ORDER =====
    @Transactional
    // WHY @Transactional?
    // Multiple DB operations!
    // If payment fails → order rollback!
    // Data consistency!
    public OrderResponse placeOrder(
            OrderRequest request,
            String customerEmail) {

        log.info("Placing order for customer: {}",
                customerEmail);

        // Step 1: Validate all products exist
        // and calculate total
        double totalAmount = 0.0;
        List<OrderItem> orderItems = new java.util.ArrayList<>();

        for (OrderItemRequest itemReq : request.getItems()) {

            // Feign call to Product Service!
            ProductResponse product = productClient
                    .getProductById(itemReq.getProductId());
            // WHY Feign here?
            // Need product name and price!
            // Cannot trust client-sent price!
            // Get real price from Product Service!

            if (!product.getActive()) {
                throw new IllegalArgumentException(
                        "Product is not available: "
                                + product.getName());
            }

            if (product.getStockQuantity()
                    < itemReq.getQuantity()) {
                throw new IllegalArgumentException(
                        "Insufficient stock for: "
                                + product.getName()
                                + ". Available: "
                                + product.getStockQuantity());
            }

            double itemTotal = product.getPrice()
                    * itemReq.getQuantity();
            totalAmount += itemTotal;

            OrderItem item = OrderItem.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .quantity(itemReq.getQuantity())
                    .unitPrice(product.getPrice())
                    .totalPrice(itemTotal)
                    .build();

            orderItems.add(item);
        }

        // Step 2: Create order
        String orderId = UUID.randomUUID().toString();
        Order order = Order.builder()
                .orderId(orderId)
                .customerEmail(customerEmail)
                .customerName(request.getCustomerName())
                .totalAmount(totalAmount)
                .status(Order.OrderStatus.PENDING)
                .deliveryAddress(
                        request.getDeliveryAddress())
                .build();

        // Add items to order
        orderItems.forEach(order::addItem);

        Order savedOrder = orderRepository.save(order);
        log.info("Order created: {}", orderId);

        // Step 3: Process payment via Feign
        try {
            PaymentRequest paymentRequest =
                    PaymentRequest.builder()
                            .orderId(orderId)
                            .customerEmail(customerEmail)
                            .amount(totalAmount)
                            .paymentMethod("CARD")
                            .build();

            PaymentResponse paymentResponse =
                    paymentClient.processPayment(paymentRequest);
            // WHY Feign for payment?
            // Synchronous! Order waits for payment!
            // Customer needs immediate confirmation!

            if ("SUCCESS".equals(
                    paymentResponse.getStatus())) {

                // Payment success!
                savedOrder.setStatus(
                        Order.OrderStatus.CONFIRMED);
                savedOrder.setPaymentId(
                        paymentResponse.getPaymentId());
                orderRepository.save(savedOrder);

                log.info("Payment successful: {}",
                        paymentResponse.getPaymentId());

                // Step 4: Publish order.placed event
                publishOrderEvent(savedOrder,
                        "ORDER_PLACED");

            } else {
                // Payment failed!
                savedOrder.setStatus(
                        Order.OrderStatus.PAYMENT_FAILED);
                orderRepository.save(savedOrder);
                log.warn("Payment failed for order: {}",
                        orderId);
            }

        } catch (Exception e) {
            log.error("Payment error: {}", e.getMessage());
            savedOrder.setStatus(
                    Order.OrderStatus.PAYMENT_FAILED);
            orderRepository.save(savedOrder);
        }

        return mapToResponse(savedOrder);
    }

    // ===== GET ORDER =====
    @Transactional(readOnly = true)
    public OrderResponse getOrder(String orderId) {
        Order order = orderRepository
                .findByOrderIdWithItems(orderId)
                // WHY WithItems?
                // JOIN FETCH — no N+1 problem!
                .orElseThrow(() ->
                        new OrderNotFoundException(orderId));
        return mapToResponse(order);
    }

    // ===== GET MY ORDERS =====
    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(
            String customerEmail) {
        return orderRepository
                .findByCustomerEmailOrderByCreatedAtDesc(
                        customerEmail)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ===== CANCEL ORDER =====
    @Transactional
    public OrderResponse cancelOrder(
            String orderId,
            String customerEmail) {

        Order order = orderRepository
                .findByOrderId(orderId)
                .orElseThrow(() ->
                        new OrderNotFoundException(orderId));

        // WHY check email?
        // Customer can only cancel THEIR orders!
        if (!order.getCustomerEmail()
                .equals(customerEmail)) {
            throw new IllegalArgumentException(
                    "You can only cancel your own orders!");
        }

        if (order.getStatus() != Order.OrderStatus.CONFIRMED
                && order.getStatus() != Order.OrderStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Cannot cancel order with status: "
                            + order.getStatus());
        }

        order.setStatus(Order.OrderStatus.CANCELLED);
        orderRepository.save(order);

        // Publish cancellation event
        publishOrderEvent(order, "ORDER_CANCELLED");

        log.info("Order cancelled: {}", orderId);
        return mapToResponse(order);
    }

    // ===== PUBLISH KAFKA EVENT =====
    private void publishOrderEvent(
            Order order, String eventType) {

        // Build event using Stream API + Builder!
        List<OrderItemEvent> itemEvents =
                order.getItems().stream()
                        .map(item ->
                                OrderItemEvent.builder()
                                .productId(item.getProductId())
                                .productName(item.getProductName())
                                .quantity(item.getQuantity())
                                .unitPrice(item.getUnitPrice())
                                .totalPrice(item.getTotalPrice())
                                .build())
                        .collect(Collectors.toList());
        // WHY Stream API here?
        // Java 8! Clean transformation!
        // Convert OrderItem list to
        // OrderItemEvent list!

        OrderEvent event = OrderEvent.builder()
                .eventType(eventType)
                .orderId(order.getOrderId())
                .customerEmail(order.getCustomerEmail())
                .customerName(order.getCustomerName())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .deliveryAddress(
                        order.getDeliveryAddress())
                .items(itemEvents)
                .eventTime(LocalDateTime.now())
                .build();

        String topic = "ORDER_PLACED".equals(eventType)
                ? ORDER_PLACED_TOPIC
                : ORDER_CANCELLED_TOPIC;

        CompletableFuture<SendResult<String, OrderEvent>>
                future = kafkaTemplate.send(
                topic,
                order.getOrderId(),
                // WHY orderId as key?
                // Same order → same partition!
                // Messages in order for same orderId!
                event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Event published: {} → {}",
                        eventType,
                        result.getRecordMetadata()
                                .partition());
            } else {
                log.error("Event publish failed: {}",
                        ex.getMessage());
            }
        });
    }

    // ===== MAPPER =====
    private OrderResponse mapToResponse(Order order) {

        List<OrderItemResponse> itemResponses
                = order.getItems().stream()
                .map(item ->
                        OrderItemResponse.builder()
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .totalPrice(item.getTotalPrice())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .orderId(order.getOrderId())
                .customerEmail(order.getCustomerEmail())
                .customerName(order.getCustomerName())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .deliveryAddress(
                        order.getDeliveryAddress())
                .paymentId(order.getPaymentId())
                .items(itemResponses)
                .createdAt(order.getCreatedAt())
                .build();
    }
}