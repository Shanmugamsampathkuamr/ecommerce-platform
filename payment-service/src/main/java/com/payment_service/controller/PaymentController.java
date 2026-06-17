package com.payment_service.controller;

import com.payment_service.dto.PaymentRequest;
import com.payment_service.dto.PaymentResponse;
import com.payment_service.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/process")
    public ResponseEntity<PaymentResponse>
    processPayment(
            @Valid @RequestBody
            PaymentRequest request) {

        log.info("Payment request for order: {}",
                request.getOrderId());

        PaymentResponse response =
                paymentService.processPayment(request);

        HttpStatus status =
                "SUCCESS".equals(
                        response.getStatus().name())
                        ? HttpStatus.CREATED
                        : HttpStatus.OK;

        return ResponseEntity
                .status(status)
                .body(response);
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentResponse>
    getPaymentByOrderId(
            @PathVariable String orderId) {
        return ResponseEntity.ok(
                paymentService.getPaymentByOrderId(
                        orderId));
    }

    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<PaymentResponse>
    refundPayment(
            @PathVariable String paymentId) {
        return ResponseEntity.ok(
                paymentService.refundPayment(paymentId));
    }
}