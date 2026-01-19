package com.shop.apiservice.integration.kafka;

import com.shop.shopcommon.dto.event.NotificationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducerService {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendNotification(NotificationEvent event) {
        log.info("Bắt đầu gửi message tới Kafka cho email: {}", event.getEmail());
        kafkaTemplate.send("notification-topic", event);
    }
}
