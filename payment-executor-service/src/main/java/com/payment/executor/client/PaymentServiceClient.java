package com.payment.executor.client;

import com.payment.commons.dto.CreatePaymentRequest;
import com.payment.commons.dto.CreatePaymentResponse;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

/**
 * HTTP Interface Client for calling the external payment-service.
 */
@HttpExchange
public interface PaymentServiceClient {

    @PostExchange("/payments")
    CreatePaymentResponse createPayment(@RequestBody CreatePaymentRequest request);
}
