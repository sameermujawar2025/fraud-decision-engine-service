package com.tao.orchestrator.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class ThreadPoolConfig {

    @Bean
    public TaskExecutor applicationTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // Enable virtual threads (Java 25)
        executor.setVirtualThreads(true);
        executor.setThreadNamePrefix("orchestrator-vt-");
        executor.initialize();
        return executor;
    }
}
