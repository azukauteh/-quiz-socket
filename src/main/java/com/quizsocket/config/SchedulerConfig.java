package com.quizsocket.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

@Configuration
public class SchedulerConfig {

    /**
     * Dedicated pool for question timeouts, separate from the WebSocket
     * message-handling threads so a slow broadcast never delays a timer fire.
     */
    @Bean
    public ScheduledExecutorService questionTimeoutScheduler() {
        return Executors.newScheduledThreadPool(4);
    }
}
