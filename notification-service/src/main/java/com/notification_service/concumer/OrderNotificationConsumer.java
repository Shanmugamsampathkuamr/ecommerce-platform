package com.notification_service.concumer;


import com.notification_service.dto.OrderEvent;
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
public class OrderNotificationConsumer {

    private final EmailService emailService;

    @KafkaListener(
            topics = "order.placed",
            groupId = "notification-order-group",
            containerFactory =
                    "orderKafkaListenerContainerFactory"
    )
    public void handleOrderPlaced(
            ConsumerRecord<String, OrderEvent> record,
            Acknowledgment ack) {

        OrderEvent event = record.value();

        try {
            log.info("\n📦 ORDER EVENT: {}",
                    event.getEventType());
            log.info("   OrderId: {}",
                    event.getOrderId());

            if ("ORDER_PLACED".equals(
                    event.getEventType())) {
                CompletableFuture<Void>
                        emailFuture = emailService
                        .sendOrderConfirmation(event);
                emailFuture.join();
            }

            ack.acknowledge();
            log.info("✅ Acknowledged: {}",
                    event.getOrderId());

        } catch (Exception e) {
            log.error("❌ Processing failed: {}",
                    e.getMessage());
            // No ack → retry → DLT after 3 attempts!
        }
    }

    @KafkaListener(
            topics = "order.cancelled",
            groupId = "notification-order-group",
            containerFactory =
                    "orderKafkaListenerContainerFactory"
    )
    public void handleOrderCancelled(
            ConsumerRecord<String, OrderEvent> record,
            Acknowledgment ack) {

        OrderEvent event = record.value();

        try {
            log.info("🔄 ORDER CANCELLED: {}",
                    event.getOrderId());

            CompletableFuture<Void> emailFuture =
                    emailService
                            .sendOrderCancellation(event);
            emailFuture.join();

            ack.acknowledge();

        } catch (Exception e) {
            log.error("❌ Cancellation email " +
                    "failed: {}", e.getMessage());
        }
    }

    @KafkaListener(
            topics = "order.placed.DLT",
            groupId = "notification-order-dlt-group"
    )
    public void handleDLT(
            ConsumerRecord<String, OrderEvent>
                    record) {

        log.error("\n🚨 ORDER DLT MESSAGE!");
        log.error("   OrderId: {}",
                record.value().getOrderId());
        log.error("   ACTION: Manual retry needed!");
        // In production:
        // → Save to DB for review
        // → Alert support team
        // → Maybe retry email manually
    }
}