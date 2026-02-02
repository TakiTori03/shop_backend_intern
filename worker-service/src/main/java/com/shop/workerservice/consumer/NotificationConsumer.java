package com.shop.workerservice.consumer;


import com.shop.shopcommon.constant.KafkaTopics;
import com.shop.shopcommon.dto.event.NotificationEvent;
import com.shop.workerservice.service.MailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final MailService mailService;

    @KafkaListener(topics = KafkaTopics.NOTIFICATION_TOPIC, groupId = "shop-worker-group")
    public void listen(NotificationEvent event) {
        log.info("Worker received a new event: Type={}, Email={}", event.type().toString(), event.email());

        String templateName = switch (event.type()) {
            case ACTIVATED_ACCOUNT -> "mail/activation-email";
            case RESET_PASSWORD -> "mail/forgotpassword-email";
            case DELETED_ACCOUNT -> "mail/deletedaccount-email";
            case CREATED_ACCOUNT -> "mail/createdaccount-email";
            case RESET_PASSS_ADMIN -> "mail/resetpasswordadmin-email";
            default -> "mail/default-email";
        };

        mailService.sendEmailFromTemplate(event, templateName);
    }
}
