package com.shop.apiservice.component;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class LocalizationUtil {
    private static MessageSource messageSource;

    public LocalizationUtil(MessageSource messageSource) {
        LocalizationUtil.messageSource = messageSource;
    }

    public static String toLocale(String msgCode, Object... args) {
        Locale locale = LocaleContextHolder.getLocale();
        try {
            return messageSource.getMessage(msgCode, args, msgCode, locale);
        } catch (Exception e) {
            return msgCode;
        }
    }
}
