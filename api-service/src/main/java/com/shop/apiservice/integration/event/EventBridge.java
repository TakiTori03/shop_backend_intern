package com.shop.apiservice.integration.event;

import com.shop.apiservice.integration.kafka.KafkaProducerService;
import com.shop.apiservice.service.UserSessionService;
import com.shop.shopcommon.dto.event.NotificationEvent;
import com.shop.shopcommon.dto.event.ProductChangedEvent;
import com.shop.shopcommon.dto.event.ViewCountEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@Slf4j
@RequiredArgsConstructor
public class EventBridge {
    private final KafkaProducerService kafkaProducerService;
    private final UserSessionService userSessionService;

    //gui kafka cho notification
//    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleNotificationEvent(NotificationEvent event) {
        log.info("Đang xử lý event tại thread: {}", Thread.currentThread().getName());
        kafkaProducerService.sendNotification(event);
    }

    //gui kafka cho viewcount feature
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleViewCountEvent(ViewCountEvent event) {
        log.info("Đang xử lý event tại thread: {}", Thread.currentThread().getName());
        kafkaProducerService.sendProductViewEvent(event);
    }

    //gui kafka cho update product ES
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleESChangedEvent(ProductChangedEvent event) {
        log.info("Đang xử lý event tại thread: {}", Thread.currentThread().getName());
        kafkaProducerService.sendESChangedEvent(event);

    }


}
