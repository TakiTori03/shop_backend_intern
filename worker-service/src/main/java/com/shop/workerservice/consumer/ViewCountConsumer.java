package com.shop.workerservice.consumer;

import com.shop.shopcommon.constant.KafkaTopics;
import com.shop.shopcommon.dto.event.ViewCountEvent;
import com.shop.workerservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ViewCountConsumer {

    private final ProductRepository productRepository;

    @KafkaListener(topics = KafkaTopics.VIEWCOUNT_TOPIC, groupId = "shop-worker-group")
    @Transactional
    public void listen(ViewCountEvent event) {
        log.info("Worker received a new event: Nhận event cap nhat {} view cho productId: {}", event.view(), event.productId());

        productRepository.updateViewCount(event.productId(), event.view());
    }
}
