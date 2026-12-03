package com.kratos.cine.config;

import java.util.Locale;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.FixedLocaleResolver;

@Configuration
public class WebConfig {

    // Fechas y textos siempre en español de Costa Rica, sin importar el navegador.
    @Bean
    public LocaleResolver localeResolver() {
        return new FixedLocaleResolver(new Locale("es", "CR"));
    }
}
