package com.notification_service.config;

import com.notification_service.dto.OrderEvent;
import com.notification_service.dto.PaymentEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.core.ConsumerFactory;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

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

    // ===== ORDER EVENT CONSUMER FACTORY =====
    @Bean
    public ConsumerFactory<String, OrderEvent>
    orderConsumerFactory() {

        Map<String, Object> config = baseConfig(
                "notification-order-group");
        config.put(
                JsonDeserializer.VALUE_DEFAULT_TYPE,
                "com.ecommerce.notification.dto.OrderEvent");

        return new DefaultKafkaConsumerFactory<>(config);
    }

    // ===== PAYMENT EVENT CONSUMER FACTORY =====
    @Bean
    public ConsumerFactory<String, PaymentEvent>
    paymentConsumerFactory() {

        Map<String, Object> config = baseConfig(
                "notification-payment-group");
        config.put(
                JsonDeserializer.VALUE_DEFAULT_TYPE,
                "com.ecommerce.notification.dto.PaymentEvent");

        return new DefaultKafkaConsumerFactory<>(config);
    }

    // ===== BASE CONFIG (SHARED!) =====
    private Map<String, Object> baseConfig(
            String groupId) {
        // WHY shared method?
        // Avoid duplicate code!
        // Same settings, different group-id!
        // DRY principle (Don't Repeat Yourself)!

        Map<String, Object> config = new HashMap<>();
        config.put(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                bootstrapServers);
        config.put(
                ConsumerConfig.GROUP_ID_CONFIG, groupId);
        config.put(
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,
                "earliest");
        config.put(
                ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG,
                false);
        config.put(
                ConsumerConfig.MAX_POLL_RECORDS_CONFIG,
                10);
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
        return config;
    }

    // ===== DLT PRODUCER =====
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

    // ===== ORDER LISTENER CONTAINER FACTORY =====
    @Bean
    public ConcurrentKafkaListenerContainerFactory
            <String, OrderEvent>
    orderKafkaListenerContainerFactory() {

        ConcurrentKafkaListenerContainerFactory
                <String, OrderEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(
                orderConsumerFactory());
        factory.setConcurrency(3);
        factory.getContainerProperties()
                .setAckMode(
                        ContainerProperties.AckMode.MANUAL);
        factory.setCommonErrorHandler(
                new DefaultErrorHandler(
                        new DeadLetterPublishingRecoverer(
                                dltKafkaTemplate()),
                        new FixedBackOff(2000L, 3)
                )
        );

        return factory;
    }

    // ===== PAYMENT LISTENER CONTAINER FACTORY =====
    @Bean
    public ConcurrentKafkaListenerContainerFactory
            <String, PaymentEvent>
    paymentKafkaListenerContainerFactory() {

        ConcurrentKafkaListenerContainerFactory
                <String, PaymentEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(
                paymentConsumerFactory());
        factory.setConcurrency(3);
        factory.getContainerProperties()
                .setAckMode(
                        ContainerProperties.AckMode.MANUAL);
        factory.setCommonErrorHandler(
                new DefaultErrorHandler(
                        new DeadLetterPublishingRecoverer(
                                dltKafkaTemplate()),
                        new FixedBackOff(2000L, 3)
                )
        );

        return factory;
    }
}