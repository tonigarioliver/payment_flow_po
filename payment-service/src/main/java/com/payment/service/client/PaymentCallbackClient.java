package com.payment.service.client;

import com.payment.commons.dto.PaymentCallbackRequest;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

/**
 * HTTP Interface Client for sending payment callbacks to payment-executor-service.
 */
@HttpExchange
public interface PaymentCallbackClient {

    @PostExchange("/callbacks/payments")
    void sendCallback(@org.springframework.web.bind.annotation.RequestBody PaymentCallbackRequest request);
}
