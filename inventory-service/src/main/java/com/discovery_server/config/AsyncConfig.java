package com.discovery_server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
// WHY @EnableAsync?
// Activates @Async processing across the app!
// Without this → @Async annotations are
// completely IGNORED, methods run normally!
public class AsyncConfig {

    @Bean(name = "inventoryTaskExecutor")
    // WHY this exact name?
    // Must match @Async("inventoryTaskExecutor")
    // in InventoryService.java EXACTLY!
    // No spaces, camelCase!
    public Executor inventoryTaskExecutor() {

        ThreadPoolTaskExecutor executor =
                new ThreadPoolTaskExecutor();

        executor.setCorePoolSize(5);
        // WHY 5?
        // 5 threads always ready and alive!
        // Handle up to 5 items in parallel
        // without creating new threads!

        executor.setMaxPoolSize(10);
        // WHY max 10?
        // If more than 5 items need processing →
        // grow up to 10 threads!
        // Prevents unlimited thread creation
        // (which could crash the server!)

        executor.setQueueCapacity(100);
        // WHY queue?
        // If all 10 threads are busy →
        // queue up to 100 pending tasks
        // instead of rejecting them!

        executor.setThreadNamePrefix(
                "inventory-async-");
        // WHY thread name prefix?
        // Logs will show "inventory-async-1",
        // "inventory-async-2" etc!
        // Easy to identify these threads
        // when debugging or reading logs!

        executor.initialize();
        // WHY initialize()?
        // Actually starts up the thread pool!
        // Without this → executor isn't ready!

        return executor;
    }
}