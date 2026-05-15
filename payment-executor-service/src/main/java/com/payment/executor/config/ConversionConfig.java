package com.payment.executor.config;

import com.payment.executor.converter.PaymentAttemptToResponseConverter;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Registers all custom converters with Spring's ConversionService.
 */
@Configuration
public class ConversionConfig implements WebMvcConfigurer {

    private final PaymentAttemptToResponseConverter attemptToResponseConverter;

    public ConversionConfig(PaymentAttemptToResponseConverter attemptToResponseConverter) {
        this.attemptToResponseConverter = attemptToResponseConverter;
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(attemptToResponseConverter);
    }
}
