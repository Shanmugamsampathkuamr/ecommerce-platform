package com.discovery_server.config;

import com.discovery_server.dto.OrderEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config
        .ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.kafka.listener
        .ContainerProperties;
import org.springframework.kafka.listener
        .DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener
        .DefaultErrorHandler;
import org.springframework.kafka.support.serializer
        .JsonDeserializer;
import org.springframework.kafka.support.serializer
        .JsonSerializer;
import org.springframework.util.backoff.FixedBackOff;

import java.util.HashMap;
import java.util.Map;

@EnableKafka
@Configuration
public class KafkaConsumerConfig {

    @Value("${kafka.bootstrap-servers}")
    private String bootstrapServers;

    // ===== CONSUMER FACTORY =====
    @Bean
    public ConsumerFactory<String, OrderEvent>
    consumerFactory() {

        Map<String, Object> config = new HashMap<>();

        config.put(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                bootstrapServers);

        config.put(
                ConsumerConfig.GROUP_ID_CONFIG,
                "inventory-group");
        // WHY inventory-group?
        // Unique group for inventory service!
        // Kafka tracks offset per group!
        // Multiple inventory instances share work!

        config.put(
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,
                "earliest");
        // WHY earliest?
        // New group → read from beginning!
        // No messages missed!

        config.put(
                ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG,
                false);
        // WHY false?
        // Manual commit!
        // Commit ONLY after stock reduced!
        // If stock reduction fails → retry!

        config.put(
                ConsumerConfig.MAX_POLL_RECORDS_CONFIG,
                10);
        // Process 10 messages at a time!

        config.put(
                ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG,
                3000);

        config.put(
                ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG,
                10000);

        config.put(
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class);

        config.put(
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                JsonDeserializer.class);

        config.put(
                JsonDeserializer.TRUSTED_PACKAGES, "*");

        config.put(
                JsonDeserializer.VALUE_DEFAULT_TYPE,
                "com.ecommerce.inventory.dto.OrderEvent");

        return new DefaultKafkaConsumerFactory<>(config);
    }

    // ===== DLT PRODUCER =====
    // Needed to send failed messages to DLT!
    @Bean
    public ProducerFactory<String, Object>
    dltProducerFactory() {

        Map<String, Object> config = new HashMap<>();
        config.put(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                bootstrapServers);
        config.put(
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class);
        config.put(
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                JsonSerializer.class);
        return new DefaultKafkaProducerFactory<>(config);
    }

    @Bean
    public KafkaTemplate<String, Object>
    dltKafkaTemplate() {
        return new KafkaTemplate<>(dltProducerFactory());
    }

    // ===== LISTENER CONTAINER FACTORY =====
    @Bean
    public ConcurrentKafkaListenerContainerFactory
            <String, OrderEvent>
    kafkaListenerContainerFactory() {

        ConcurrentKafkaListenerContainerFactory
                <String, OrderEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(consumerFactory());

        factory.setConcurrency(3);
        // WHY 3?
        // 3 partitions → 3 threads!
        // Each thread reads one partition!
        // Parallel processing! Fast!

        factory.getContainerProperties()
                .setAckMode(
                        ContainerProperties.AckMode.MANUAL);
        // WHY MANUAL?
        // Acknowledge ONLY after stock reduced!
        // If fails → no ack → retry!
        // Zero inventory loss!

        // ===== ERROR HANDLER WITH DLT =====
        factory.setCommonErrorHandler(
                new DefaultErrorHandler(
                        new DeadLetterPublishingRecoverer(
                                dltKafkaTemplate()),
                        // WHY DLT?
                        // After 3 retries →
                        // send to order.placed.DLT!
                        // Manual investigation!
                        // Stock might need manual update!
                        new FixedBackOff(2000L, 3)
                        // Retry 3 times, 2 sec gap!
                )
        );

        return factory;
    }
}