package com.payment_service.service;


import com.payment_service.dto.PaymentRequest;
import com.payment_service.dto.PaymentResponse;
import com.payment_service.entity.Payment;
import com.payment_service.event.PaymentEvent;
import com.payment_service.exception.PaymentNotFoundException;
import com.payment_service.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    @Transactional(
            isolation = Isolation.SERIALIZABLE,
            rollbackFor = Exception.class
    )
    public PaymentResponse processPayment(PaymentRequest request){

        log.info("Proccessing payment for order:{}",request.getOrderId());

        if (paymentRepository.existsByOrderId(request.getOrderId())) {
            Payment existing = paymentRepository
                    .findByOrderId(request.getOrderId())
                    .get();

            log.warn("Duplicate payment for order:{}", request.getOrderId());
            return mapToResponse(existing, "Payment already processed!");
        }
            String paymentId = UUID.randomUUID().toString();
            String transactionId = "TXN-" + System.currentTimeMillis();

            boolean paymentSuccess = simulatePayment(request.getAmount(),request.getPaymentMethod());

            Payment payment;
            if (paymentSuccess){
                payment = Payment.builder()
                        .paymentId(paymentId)
                        .orderId(request.getOrderId())
                        .customerEmail(request.getCustomerEmail())
                        .amount(request.getAmount())
                        .paymentMethod(request.getPaymentMethod())
                        .status(Payment.PaymentStatus.SUCCESS)
                        .transactionId(transactionId)
                        .build();

                Payment saved = paymentRepository.save(payment);
                log.info("payment SUCCESS: {}",paymentId);

                publishPaymentEvent(saved,"PAYMENT_SUCCESS",null);

                return mapToResponse(saved,"Payment successful!");
            }else {
                payment = Payment.builder()
                        .paymentId(paymentId)
                        .orderId(request.getOrderId())
                        .customerEmail(
                                request.getCustomerEmail())
                        .amount(request.getAmount())
                        .paymentMethod(
                                request.getPaymentMethod())
                        .status(Payment.PaymentStatus.FAILED)
                        .failureReason(
                                "Insufficient funds!")
                        .build();

                Payment saved = paymentRepository.save(
                        payment);
                log.warn("Payment FAILED: {}",
                        paymentId);

                // Publish failure event
                publishPaymentEvent(
                        saved, "PAYMENT_FAILED",
                        "Insufficient funds!");

                return mapToResponse(saved,
                        "Payment failed!");
            }

        }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByOrderId(
            String orderId) {

        Payment payment = paymentRepository
                .findByOrderId(orderId)
                .orElseThrow(() ->
                        new PaymentNotFoundException(
                                "Payment not found for order: "
                                        + orderId));

        return mapToResponse(payment, "Success");
    }

    @Transactional(
            isolation = Isolation.SERIALIZABLE,
            rollbackFor = Exception.class
    )
    public PaymentResponse refundPayment(
            String paymentId) {

        log.info("Processing refund: {}", paymentId);

        Payment payment = paymentRepository
                .findByPaymentId(paymentId)
                .orElseThrow(() ->
                        new PaymentNotFoundException(
                                "Payment not found: " + paymentId));

        if (payment.getStatus()
                != Payment.PaymentStatus.SUCCESS) {
            throw new IllegalArgumentException(
                    "Can only refund successful payments!");
        }

        payment.setStatus(Payment.PaymentStatus.REFUNDED);
        Payment saved = paymentRepository.save(payment);

        publishPaymentEvent(
                saved, "PAYMENT_REFUNDED", null);

        log.info("Refund processed: {}", paymentId);

        return mapToResponse(saved,
                "Refund processed successfully!");
    }

    private boolean simulatePayment(
            Double amount, String method) {
        // WHY simulate?
        // Real: call Razorpay/Stripe API!
        // For learning: simulate 90% success!
        // 10% failure to test error handling!

        if (amount > 100000) {
            // Large amount → fail for demo!
            return false;
        }
        // 90% success rate simulation
        return Math.random() > 0.1;
    }

    private void publishPaymentEvent(
            Payment payment,
            String eventType,
            String failureReason) {

        PaymentEvent event = PaymentEvent.builder()
                .eventType(eventType)
                .paymentId(payment.getPaymentId())
                .orderId(payment.getOrderId())
                .customerEmail(
                        payment.getCustomerEmail())
                .amount(payment.getAmount())
                .paymentMethod(
                        payment.getPaymentMethod())
                .status(payment.getStatus().name())
                .failureReason(failureReason)
                .transactionId(
                        payment.getTransactionId())
                .eventTime(LocalDateTime.now())
                .build();
        String topic =
                "PAYMENT_SUCCESS".equals(eventType)
                        || "PAYMENT_REFUNDED".equals(eventType)
                        ? "payment.completed"
                        : "payment.failed";

        CompletableFuture<SendResult<String,
                                PaymentEvent>> future =
                kafkaTemplate.send(
                        topic,
                        payment.getOrderId(),
                        event);
        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Payment event published: "
                                + "{} → partition {}",
                        eventType,
                        result.getRecordMetadata()
                                .partition());
            } else {
                log.error("Payment event failed: {}",ex.getMessage());
            }
        });
    }

    private PaymentResponse mapToResponse(
            Payment payment, String message) {
        return PaymentResponse.builder()
                .paymentId(payment.getPaymentId())
                .orderId(payment.getOrderId())
                .customerEmail(
                        payment.getCustomerEmail())
                .amount(payment.getAmount())
                .paymentMethod(
                        payment.getPaymentMethod())
                .status(payment.getStatus())
                .message(message)
                .transactionId(
                        payment.getTransactionId())
                .createdAt(payment.getCreatedAt())
                .build();
    }



    }


