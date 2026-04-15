package com.shop.apiservice.integration.kafka;

import com.shop.shopcommon.constant.KafkaTopics;
import com.shop.shopcommon.dto.event.NotificationEvent;
import com.shop.shopcommon.dto.event.ProductChangedEvent;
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
        log.info("Bắt đầu gửi message tới Kafka cho email: {}", event.email());
        kafkaTemplate.send(KafkaTopics.NOTIFICATION_TOPIC, event);
    }

    public void sendProductViewEvent(ViewCountEvent event) {
        log.info("Cap nhat view count event cho id: {} với {} lượt xem", event.productId(), event.view());
        kafkaTemplate.send(KafkaTopics.VIEWCOUNT_TOPIC, event);
    }

    public void sendESChangedEvent(ProductChangedEvent event) {
        log.info("Cap nhat product ES cho product : {} ", event.product().getName());
        kafkaTemplate.send(KafkaTopics.ESCHANGED_TOPIC, event);
    }
}
