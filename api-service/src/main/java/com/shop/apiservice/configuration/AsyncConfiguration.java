package com.shop.apiservice.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AsyncConfiguration {
    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5); // Số lượng thread luôn duy trì
        executor.setMaxPoolSize(10); // Số lượng thread tối đa khi hàng đợi đầy
        executor.setQueueCapacity(100); // Số lượng task chờ trong hàng đợi
        executor.setThreadNamePrefix("ShopAsync-");
        executor.initialize();
        return executor;
    }
}
