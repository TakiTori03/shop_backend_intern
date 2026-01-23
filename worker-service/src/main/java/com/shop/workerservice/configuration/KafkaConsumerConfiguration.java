package com.shop.workerservice.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConsumerConfiguration {

    @Bean
    public DefaultErrorHandler errorHandler(KafkaOperations<Object, Object> template) {
        // Thử lại 3 lần, mỗi lần cách nhau 5 giây
        var recoverer = new DeadLetterPublishingRecoverer(template);
        var backOff = new FixedBackOff(5000L, 3);
        return new DefaultErrorHandler(recoverer, backOff);
    }
}
