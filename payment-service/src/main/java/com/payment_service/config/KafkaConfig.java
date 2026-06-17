package com.payment_service.config;


import com.payment_service.event.PaymentEvent;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConfig {

    @Value("${kafka.bootstrap-servers}")
    private String boostrapServers;


    @Bean
    public ProducerFactory<String , PaymentEvent> producerFactory(){
        Map<String , Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, boostrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        config.put(ProducerConfig.ACKS_CONFIG,"all");
        config.put(ProducerConfig.RETRIES_CONFIG,3);
        config.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG,true);
        config.put(ProducerConfig.LINGER_MS_CONFIG,5);
        config.put(ProducerConfig.COMPRESSION_TYPE_CONFIG,"snappy");
        return new DefaultKafkaProducerFactory<>(config);
    }

    @Bean
    public KafkaTemplate<String, PaymentEvent> kafkaTemplate(){
        return new KafkaTemplate<>(producerFactory());
    }

    @Bean
    public NewTopic paymentCompletedTopic() {
        return TopicBuilder
                .name("payment.completed")
                .partitions(3)
                .replicas(3)
                .build();
    }

    @Bean
    public NewTopic paymentFailedTopic() {
        return TopicBuilder
                .name("payment.failed")
                .partitions(3)
                .replicas(3)
                .build();
    }

    @Bean
    public NewTopic paymentDLTTopic() {
        return TopicBuilder
                .name("payment.completed.DLT")
                .partitions(3)
                .replicas(3)
                .build();
    }

}
