package com.payment.service.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.payment.service.converter.CreatePaymentRequestToQueuedPaymentConverter;

/**
 * Registers all custom converters with Spring's ConversionService.
 */
@Configuration
public class ConversionConfig implements WebMvcConfigurer {

    private final CreatePaymentRequestToQueuedPaymentConverter requestToQueuedPaymentConverter;

    public ConversionConfig(CreatePaymentRequestToQueuedPaymentConverter requestToQueuedPaymentConverter) {
        this.requestToQueuedPaymentConverter = requestToQueuedPaymentConverter;
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(requestToQueuedPaymentConverter);
    }
}
