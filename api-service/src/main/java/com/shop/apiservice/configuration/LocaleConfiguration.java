package com.shop.apiservice.configuration;


import com.shop.shopcommon.constant.AppConstants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.Arrays;
import java.util.Locale;

@Configuration
public class LocaleConfiguration {

    @Bean
    public AcceptHeaderLocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver();

        resolver.setSupportedLocales(Arrays.asList(
                new Locale("vi"),
                new Locale("en")
        ));

        resolver.setDefaultLocale(new Locale(AppConstants.DEFAULT_LANGUAGE));
        return resolver;
    }
}
