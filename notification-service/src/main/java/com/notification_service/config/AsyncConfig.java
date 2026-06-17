package com.notification_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
// WHY @EnableAsync?
// Activates @Async processing!
// Without this → @Async is completely
// ignored, methods run normally (blocking)!
public class AsyncConfig {

    @Bean(name = "notificationTaskExecutor")
    // WHY this exact name?
    // Must match @Async("notificationTaskExecutor")
    // in EmailService.java EXACTLY!
    // camelCase, no spaces!
    public Executor notificationTaskExecutor() {

        ThreadPoolTaskExecutor executor =
                new ThreadPoolTaskExecutor();

        executor.setCorePoolSize(5);
        // WHY 5?
        // 5 threads always ready!
        // Send up to 5 emails/notifications
        // in parallel without delay!

        executor.setMaxPoolSize(10);
        // WHY max 10?
        // Burst traffic (many orders at once)
        // → grow up to 10 threads!

        executor.setQueueCapacity(50);
        // WHY queue?
        // If all 10 threads busy →
        // queue up to 50 pending notification
        // tasks instead of rejecting them!

        executor.setThreadNamePrefix(
                "notification-async-");
        // WHY thread name prefix?
        // Logs show "notification-async-1" etc!
        // Easy to verify parallel execution!

        executor.initialize();
        return executor;
    }
}