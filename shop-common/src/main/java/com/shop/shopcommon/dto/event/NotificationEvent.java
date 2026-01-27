package com.shop.shopcommon.dto.event;

import com.shop.shopcommon.constant.MailActionType;

import java.io.Serializable;
import java.util.Map;


public record NotificationEvent(
        String email,
        String subject,
        MailActionType type,
        Map<String, Object> params
) implements Serializable {
    public static NotificationEvent of(String email, String subject, MailActionType type, Map<String, Object> params) {
        return new NotificationEvent(email, subject, type, params);
    }
}
