package com.order_service.config;


import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic orderPlacedTopic() {
        return TopicBuilder
                .name("order.placed")
                .partitions(3)
                .replicas(3)
                .build();
        // Auto creates topic when app starts!
    }

    @Bean
    public NewTopic orderCancelledTopic() {
        return TopicBuilder
                .name("order.cancelled")
                .partitions(3)
                .replicas(3)
                .build();
    }

    @Bean
    public NewTopic orderDLTTopic() {
        return TopicBuilder
                .name("order.placed.DLT")
                .partitions(3)
                .replicas(3)
                .build();
    }
}
