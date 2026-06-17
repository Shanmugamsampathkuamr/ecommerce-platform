package com.payment_service.repository;

import com.payment_service.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment,Long> {


    Optional<Payment> findByOrderId(String orderId);

    boolean existsByOrderId(String orderId);


    List<Payment> findByCustomerEmail(String customerEmail);

    List<Payment> findByStatus(Payment.PaymentStatus status);

    Optional<Payment> findByPaymentId(String id);
}