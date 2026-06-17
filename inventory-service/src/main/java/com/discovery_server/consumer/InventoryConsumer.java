package com.discovery_server.consumer;

import com.discovery_server.dto.OrderEvent;
import com.discovery_server.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryConsumer {

    private final InventoryService inventoryService;

    // ===== CONSUME ORDER PLACED — NOW PARALLEL! =====
    @KafkaListener(
            topics = "order.placed",
            groupId = "inventory-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleOrderPlaced(
            ConsumerRecord<String, OrderEvent> record,
            Acknowledgment ack) {

        OrderEvent event = record.value();

        try {
            log.info("\n📦 ORDER EVENT RECEIVED");
            log.info("   EventType : {}",
                    event.getEventType());
            log.info("   OrderId   : {}",
                    event.getOrderId());
            log.info("   Customer  : {}",
                    event.getCustomerEmail());
            log.info("   Partition : {}",
                    record.partition());
            log.info("   Offset    : {}",
                    record.offset());

            if (!"ORDER_PLACED".equals(
                    event.getEventType())) {
                log.info("Skipping non-placed event: {}",
                        event.getEventType());
                ack.acknowledge();
                return;
            }

            // ✅ FIXED: launch ALL stock reductions
            // in PARALLEL using @Async + Stream API!
            List<CompletableFuture<Void>> futures =
                    event.getItems().stream()
                            .map(item -> {
                                log.info(
                                        "Launching async " +
                                                "reduction: " +
                                                "productId={}, qty={}",
                                        item.getProductId(),
                                        item.getQuantity());
                                return inventoryService
                                        .reduceStock(
                                                item.getProductId(),
                                                item.getQuantity(),
                                                event.getOrderId());
                            })
                            .collect(Collectors.toList());
            // WHY Stream + map here?
            // Java 8! For each item, immediately
            // KICK OFF its async reduceStock() call,
            // collecting the resulting Futures!
            // All items start processing in
            // PARALLEL threads at this point!

            CompletableFuture.allOf(
                            futures.toArray(
                                    new CompletableFuture[0]))
                    .join();
            // WHY .join() and not .get()?
            // .join() throws an UNCHECKED exception
            // if any future failed — perfect for
            // catching in our try-catch below!
            // .get() would force us to also catch
            // the checked ExecutionException!
            //
            // WHY wait here at all?
            // We must be SURE every single item's
            // stock was reduced successfully BEFORE
            // acknowledging the Kafka message!
            // If we acknowledge too early and one
            // item's reduction actually failed in
            // the background, the message is lost
            // forever — Kafka thinks it's done!

            log.info("✅ All items processed in " +
                            "parallel for order: {}",
                    event.getOrderId());

            // WHY acknowledge only AFTER join()?
            // By this line, EVERY item's stock has
            // been confirmed reduced! Safe to mark
            // this message as fully processed!
            ack.acknowledge();

        } catch (Exception e) {
            // ✅ This now correctly catches
            // exceptions that traveled back from
            // any failed async reduceStock() call,
            // via completeExceptionally()!
            log.error("❌ Inventory update failed: {}",
                    e.getMessage());
            // WHY NOT acknowledge on failure?
            // Don't ack → Kafka retries the WHOLE
            // message (including all items) after
            // the configured backoff!
            // After 3 retries → goes to DLT for
            // manual investigation!
        }
    }

    // ===== CONSUME ORDER CANCELLED ===== (unchanged)
    // WHY left as-is (not async)?
    // Cancellation usually has fewer items and
    // isn't on the critical "fast response" path
    // like placing an order is!
    @KafkaListener(
            topics = "order.cancelled",
            groupId = "inventory-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleOrderCancelled(
            ConsumerRecord<String, OrderEvent> record,
            Acknowledgment ack) {

        OrderEvent event = record.value();

        try {
            log.info("🔄 ORDER CANCELLED: {}",
                    event.getOrderId());

            event.getItems().forEach(item ->
                    inventoryService.restoreStock(
                            item.getProductId(),
                            item.getQuantity(),
                            event.getOrderId())
            );

            log.info("✅ Stock restored for order: {}",
                    event.getOrderId());

            ack.acknowledge();

        } catch (Exception e) {
            log.error("❌ Stock restore failed: {}",
                    e.getMessage());
        }
    }

    // ===== CONSUME DLT ===== (unchanged)
    @KafkaListener(
            topics = "order.placed.DLT",
            groupId = "inventory-dlt-group"
    )
    public void handleDLT(
            ConsumerRecord<String, OrderEvent> record) {

        log.error("\n🚨 DLT MESSAGE!");
        log.error("   OrderId: {}",
                record.value().getOrderId());
        log.error("   ACTION: Manual stock " +
                "update needed!");
    }
}