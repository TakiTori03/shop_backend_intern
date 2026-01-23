package com.shop.shopcommon.dto.event;

import com.shop.shopcommon.constant.ActionType;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;

import java.io.Serializable;
import java.util.Map;

@Builder
@Jacksonized
public record NotificationEvent(
        String email,
        String subject,
        ActionType type,
        Map<String, Object> params
) implements Serializable {
}
