package com.payment.service.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

/**
 * Configures the HTTP Interface Client for callbacks to payment-executor-service.
 */
@Configuration
public class PaymentCallbackClientConfig {

    @Value("${payment.callback.base-url}")
    private String callbackBaseUrl;

    @Bean
    public PaymentCallbackClient paymentCallbackClient() {
        RestClient restClient = RestClient.builder()
                .baseUrl(callbackBaseUrl)
                .build();

        HttpServiceProxyFactory factory = HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build();

        return factory.createClient(PaymentCallbackClient.class);
    }
}
