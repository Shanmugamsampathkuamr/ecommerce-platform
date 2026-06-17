package com.order_service;


import com.order_service.Event.OrderEvent;
import com.order_service.client.PaymentClient;
import com.order_service.client.ProductClient;
import com.order_service.dto.*;
import com.order_service.model.Order;
import com.order_service.repository.OrderRepository;
import com.order_service.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Order Service Tests")
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductClient productClient;
    // WHY mock Feign client?
    // We don't want a REAL HTTP call to
    // Product Service during a unit test!
    // We control exactly what it returns!

    @Mock
    private PaymentClient paymentClient;

    @Mock
    private KafkaTemplate<String, OrderEvent>
            kafkaTemplate;

    @InjectMocks
    private OrderService orderService;
    // WHY @InjectMocks?
    // Creates a REAL OrderService, but
    // injects all the FAKE (@Mock) objects
    // above into it!

    @Captor
    private ArgumentCaptor<OrderEvent> eventCaptor;
    // WHY @Captor?
    // Lets us CAPTURE the exact OrderEvent
    // object that gets sent to Kafka, so we
    // can assert on its contents!

    private OrderRequest validRequest;
    private ProductResponse mockProduct;
    private PaymentResponse successPayment;

    @BeforeEach
    void setUp() {
        // WHY @BeforeEach?
        // Runs before EVERY single test,
        // giving each test a fresh,
        // predictable starting point!

        OrderItemRequest item = new OrderItemRequest();
        item.setProductId(1L);
        item.setQuantity(2);

        validRequest = new OrderRequest();
        validRequest.setCustomerName("Sampath Kumar");
        validRequest.setDeliveryAddress(
                "Tamil Nadu, India");
        validRequest.setItems(List.of(item));

        mockProduct = new ProductResponse();
        mockProduct.setId(1L);
        mockProduct.setName("Basmati Rice");
        mockProduct.setPrice(500.0);
        mockProduct.setStockQuantity(50);
        mockProduct.setActive(true);

        successPayment = new PaymentResponse(
                "PAY-123", "SUCCESS",
                "Payment successful!");
    }

    @Test
    @DisplayName(
            "Should place order successfully " +
                    "when product available and payment succeeds")
    void shouldPlaceOrderSuccessfully() {

        // ===== ARRANGE =====
        when(productClient.getProductById(1L))
                .thenReturn(mockProduct);

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));
        // WHY thenAnswer here instead of
        // thenReturn?
        // We want save() to return WHATEVER
        // Order object was passed in (with its
        // generated fields), simulating a real
        // JPA save() behaviour!

        when(paymentClient.processPayment(
                any(PaymentRequest.class)))
                .thenReturn(successPayment);

        CompletableFuture<SendResult<String,
                OrderEvent>> future =
                CompletableFuture.completedFuture(null);
        when(kafkaTemplate.send(
                anyString(), anyString(),
                any(OrderEvent.class)))
                .thenReturn(future);

        // ===== ACT =====
        OrderResponse response = orderService
                .placeOrder(
                        validRequest, "sampath@gmail.com");

        // ===== ASSERT =====
        assertNotNull(response,
                "Order response should not be null!");
        assertEquals(
                Order.OrderStatus.CONFIRMED,
                response.getStatus(),
                "Order should be CONFIRMED after " +
                        "successful payment!");
        assertEquals(1000.0,
                response.getTotalAmount(),
                "Total should be price(500) * qty(2)!");

        // Verify Kafka was called with correct data
        verify(kafkaTemplate, times(1)).send(
                eq("order.placed"),
                anyString(),
                eventCaptor.capture());

        OrderEvent capturedEvent =
                eventCaptor.getValue();
        assertEquals("ORDER_PLACED",
                capturedEvent.getEventType());
        assertEquals("sampath@gmail.com",
                capturedEvent.getCustomerEmail());
    }

    @Test
    @DisplayName(
            "Should mark order as PAYMENT_FAILED " +
                    "when payment fails")
    void shouldMarkPaymentFailedWhenPaymentFails() {

        when(productClient.getProductById(1L))
                .thenReturn(mockProduct);

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        PaymentResponse failedPayment =
                new PaymentResponse(
                        null, "FAILED", "Insufficient funds!");
        when(paymentClient.processPayment(
                any(PaymentRequest.class)))
                .thenReturn(failedPayment);

        OrderResponse response = orderService
                .placeOrder(
                        validRequest, "sampath@gmail.com");

        assertEquals(
                Order.OrderStatus.PAYMENT_FAILED,
                response.getStatus());

        // WHY verify Kafka NEVER called?
        // If payment failed, we should NOT
        // publish an "order placed" event!
        // Inventory and Notification services
        // must NOT act on a failed order!
        verify(kafkaTemplate, never()).send(
                anyString(), anyString(), any());
    }

    @Test
    @DisplayName(
            "Should throw exception when product " +
                    "has insufficient stock")
    void shouldThrowExceptionForInsufficientStock() {

        mockProduct.setStockQuantity(1);
        // Only 1 in stock, but order requests 2!

        when(productClient.getProductById(1L))
                .thenReturn(mockProduct);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        validRequest, "sampath@gmail.com"),
                "Should throw when requested " +
                        "quantity exceeds available stock!");

        // Order should NEVER be saved if
        // validation fails BEFORE creation!
        verify(orderRepository, never())
                .save(any(Order.class));
    }

    @Test
    @DisplayName(
            "Should throw exception when product " +
                    "is inactive")
    void shouldThrowExceptionForInactiveProduct() {

        mockProduct.setActive(false);

        when(productClient.getProductById(1L))
                .thenReturn(mockProduct);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        validRequest, "sampath@gmail.com"));
    }

    @Test
    @DisplayName(
            "Should cancel order and publish " +
                    "cancellation event")
    void shouldCancelOrderSuccessfully() {

        Order existingOrder = Order.builder()
                .orderId("ORD-123")
                .customerEmail("sampath@gmail.com")
                .status(Order.OrderStatus.CONFIRMED)
                .items(List.of())
                .build();

        when(orderRepository.findByOrderId(
                "ORD-123"))
                .thenReturn(Optional.of(existingOrder));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        CompletableFuture<SendResult<String,
                OrderEvent>> future =
                CompletableFuture.completedFuture(null);
        when(kafkaTemplate.send(
                anyString(), anyString(), any()))
                .thenReturn(future);

        OrderResponse response = orderService
                .cancelOrder(
                        "ORD-123", "sampath@gmail.com");

        assertEquals(
                Order.OrderStatus.CANCELLED,
                response.getStatus());

        verify(kafkaTemplate, times(1)).send(
                eq("order.cancelled"),
                anyString(), any());
    }

    @Test
    @DisplayName(
            "Should NOT allow cancelling " +
                    "another customer's order")
    void shouldNotAllowCancellingOthersOrder() {

        Order existingOrder = Order.builder()
                .orderId("ORD-123")
                .customerEmail("someone-else@gmail.com")
                .status(Order.OrderStatus.CONFIRMED)
                .items(List.of())
                .build();

        when(orderRepository.findByOrderId(
                "ORD-123"))
                .thenReturn(Optional.of(existingOrder));

        // sampath tries to cancel SOMEONE
        // ELSE'S order!
        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.cancelOrder(
                        "ORD-123", "sampath@gmail.com"),
                "Should not allow cancelling " +
                        "another customer's order!");
    }
}
