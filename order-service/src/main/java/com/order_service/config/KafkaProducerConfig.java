package com.order_service.config;

import com.order_service.Event.OrderEvent;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.*;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaProducerConfig {

    @Value("${kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Bean
    public ProducerFactory<String, OrderEvent>
    producerFactory() {

        Map<String, Object> config = new HashMap<>();

        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                JsonSerializer.class);

        // Production settings!
        config.put(ProducerConfig.ACKS_CONFIG, "all");
        // All 3 brokers confirm!

        config.put(ProducerConfig.RETRIES_CONFIG, 3);
        // Retry 3 times on failure!

        config.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG,
                true);
        // No duplicate messages!

        config.put(ProducerConfig.BATCH_SIZE_CONFIG, 16384);
        // Batch 16KB messages!

        config.put(ProducerConfig.LINGER_MS_CONFIG, 5);
        // Wait 5ms to fill batch!

        config.put(ProducerConfig.COMPRESSION_TYPE_CONFIG,
                "snappy");
        // Compress messages!

        config.put(
                ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG,
                30000);

        return new DefaultKafkaProducerFactory<>(config);
    }

    @Bean
    public KafkaTemplate<String, OrderEvent>
    kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }
}