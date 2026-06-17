package com.notification_service.concumer;

import com.notification_service.dto.PaymentEvent;
import com.notification_service.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentNotificationConsumer {

    private final EmailService emailService;

    @KafkaListener(
            topics = "payment.completed",
            groupId = "notification-payment-group",
            containerFactory =
                    "paymentKafkaListenerContainerFactory"
    )
    public void handlePaymentCompleted(
            ConsumerRecord<String, PaymentEvent>
                    record,
            Acknowledgment ack) {

        PaymentEvent event = record.value();

        try {
            log.info("\n💳 PAYMENT EVENT: {}",
                    event.getEventType());
            log.info("   PaymentId: {}",
                    event.getPaymentId());

            if ("PAYMENT_SUCCESS".equals(
                    event.getEventType())) {
                CompletableFuture<Void> emailFuture =
                        emailService
                                .sendPaymentSuccess(event);
                emailFuture.join();
            }

            ack.acknowledge();
            log.info("✅ Acknowledged payment: {}",
                    event.getPaymentId());

        } catch (Exception e) {
            log.error("❌ Payment email failed: {}",
                    e.getMessage());
        }
    }

    @KafkaListener(
            topics = "payment.failed",
            groupId = "notification-payment-group",
            containerFactory =
                    "paymentKafkaListenerContainerFactory"
    )
    public void handlePaymentFailed(
            ConsumerRecord<String, PaymentEvent>
                    record,
            Acknowledgment ack) {

        PaymentEvent event = record.value();

        try {
            log.info("⚠️ PAYMENT FAILED: {}",
                    event.getPaymentId());

            CompletableFuture<Void> emailFuture =
                    emailService
                            .sendPaymentFailure(event);
            emailFuture.join();

            ack.acknowledge();

        } catch (Exception e) {
            log.error("❌ Failure email failed: {}",
                    e.getMessage());
        }
    }

    @KafkaListener(
            topics = "payment.completed.DLT",
            groupId = "notification-payment-dlt-group"
    )
    public void handleDLT(
            ConsumerRecord<String, PaymentEvent>
                    record) {

        log.error("\n🚨 PAYMENT DLT MESSAGE!");
        log.error("   PaymentId: {}",
                record.value().getPaymentId());
        log.error("   ACTION: Manual review needed!");
    }
}