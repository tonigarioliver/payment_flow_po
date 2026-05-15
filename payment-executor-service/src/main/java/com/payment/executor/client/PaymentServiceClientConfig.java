package com.payment.executor.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

/**
 * Configures the HTTP Interface Client for the external payment-service.
 */
@Configuration
public class PaymentServiceClientConfig {

    @Value("${payment.service.base-url}")
    private String paymentServiceBaseUrl;

    @Bean
    public PaymentServiceClient paymentServiceClient() {
        RestClient restClient = RestClient.builder()
                .baseUrl(paymentServiceBaseUrl)
                .build();

        HttpServiceProxyFactory factory = HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build();

        return factory.createClient(PaymentServiceClient.class);
    }
}
