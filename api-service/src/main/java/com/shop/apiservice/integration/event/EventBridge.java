package com.shop.apiservice.integration.event;

import com.shop.apiservice.integration.kafka.KafkaProducerService;
import com.shop.apiservice.service.UserSessionService;
import com.shop.shopcommon.constant.ActionType;
import com.shop.shopcommon.dto.event.NotificationEvent;
import com.shop.shopcommon.dto.event.ViewCountEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@Slf4j
@RequiredArgsConstructor
public class EventBridge {
    private final KafkaProducerService kafkaProducerService;
    private final UserSessionService userSessionService;

    //gui kafka cho notification (tam thoi bao gom ca xu ly session cho soft task)
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleNotificationEvent(NotificationEvent event) {
        log.info("Đang xử lý event tại thread: {}", Thread.currentThread().getName());
        //(tam thoi xoa session cho user)
        if (event.type() == ActionType.DELETED_ACCOUNT) {
            log.info("Xoa session cho user: {}", (Long) event.params().get("id"));
            //xoa toan bo session cho user do
            userSessionService.deleteALlSessionsByUserId((Long) event.params().get("id"));
        }

        //day len kafka gui mail cho user
        kafkaProducerService.sendNotification(event);
    }

    //gui kafka cho viewcount feature
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleViewCountEvent(ViewCountEvent event) {
        //day len kafka gui mail cho user
        kafkaProducerService.sendProductViewEvent(event);
    }

}
