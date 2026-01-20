package com.shop.apiservice.integration.kafka;

import com.shop.shopcommon.constant.KafkaTopics;
import com.shop.shopcommon.dto.event.NotificationEvent;
import com.shop.shopcommon.dto.event.ViewCountEvent;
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
        kafkaTemplate.send(KafkaTopics.NOTIFICATION_TOPIC, event);
    }

    public void sendProductViewEvent(ViewCountEvent event) {
        log.info("Gửi view count event cho slug: {} với {} lượt xem", event.getSlug(), event.getViews());
        kafkaTemplate.send(KafkaTopics.VIEWCOUNT_TOPIC, event);
    }
}
