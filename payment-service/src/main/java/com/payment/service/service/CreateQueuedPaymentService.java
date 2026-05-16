package com.payment.service.service;

import com.payment.commons.dto.CreatePaymentRequest;
import com.payment.commons.enums.PaymentScenarioType;
import com.payment.service.model.QueuedPayment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service

public class CreateQueuedPaymentService {
    @Value("${payment.queue.delay-seconds:10}")
    private int delaySeconds;

    public QueuedPayment create(final CreatePaymentRequest request, final PaymentScenarioType paymentScenarioType) {
        final var now = Instant.now();
        return new QueuedPayment(
                request.paymentId(),
                request.callbackUrl(),
                paymentScenarioType,
                now,
                now.plusSeconds(delaySeconds)
        );

    }
}



