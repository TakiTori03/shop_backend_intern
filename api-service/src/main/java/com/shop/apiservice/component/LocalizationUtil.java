package com.shop.apiservice.component;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

@Component
public class LocalizationUtil {
    private static MessageSource messageSource;

    public LocalizationUtil(MessageSource messageSource) {
        LocalizationUtil.messageSource = messageSource;
    }

    public static String toLocale(String msgCode, Object... args) {
        return messageSource.getMessage(msgCode, args, LocaleContextHolder.getLocale());
    }
}
