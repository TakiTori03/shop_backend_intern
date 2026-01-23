package com.shop.workerservice.service;

import com.shop.shopcommon.constant.AppConstants;
import com.shop.shopcommon.dto.event.NotificationEvent;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
@Slf4j
public class MailService {
    private final JavaMailSender javaMailSender;
    private final SpringTemplateEngine templateEngine;

    private void sendEmailSync(String to, String subject, String content, boolean isMultipart, boolean isHtml) {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        try {
            MimeMessageHelper message = new MimeMessageHelper(mimeMessage, isMultipart, StandardCharsets.UTF_8.name());
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content, isHtml);

            javaMailSender.send(mimeMessage);
            log.info("Sent email to User '{}' with subject '{}'", to, subject);
        } catch (MailException | MessagingException e) {
            log.warn("Email could not be sent to user '{}'", to, e);
            throw new RuntimeException(e); // Throw để Kafka Retry nếu cần
        }
    }

    // Hàm xử lý Template
    public void sendEmailFromTemplate(NotificationEvent event, String templateName) {
        if (event.email() == null) {
            log.debug("Email doesn't exist for event");
            return;
        }

        Context context = new Context();
        // Đổ toàn bộ params từ Kafka (link, username, key...) vào context của Thymeleaf
        context.setVariables(event.params());

        // Bổ sung các biến môi trường cấu hình sẵn
        context.setVariable("email", event.email());
        context.setVariable("subject", event.subject());
        context.setVariable("baseUrl", AppConstants.BACKEND_HOST);
        context.setVariable("prefix", AppConstants.BACKEND_PREFIX);
        context.setVariable("frontEndUrl", AppConstants.FRONTEND_HOST);

        String content = templateEngine.process(templateName, context);

        // Gửi mail đồng bộ (vì Worker đã chạy bất đồng bộ với API rồi)
        this.sendEmailSync(event.email(), event.subject(), content, false, true);
    }
}
