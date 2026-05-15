package com.payment.service.converter;

import com.payment.commons.dto.CreatePaymentRequest;
import com.payment.service.model.QueuedPayment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Converts a CreatePaymentRequest into a QueuedPayment with TTL metadata.
 * The scenarioType is null at this stage and must be set via withScenarioType() before enqueuing.
 */
@Component
public class CreatePaymentRequestToQueuedPaymentConverter implements Converter<CreatePaymentRequest, QueuedPayment> {

    @Value("${payment.queue.delay-seconds:10}")
    private int delaySeconds;

    @Override
    public QueuedPayment convert(final CreatePaymentRequest source) {
        final var now = Instant.now();
        return new QueuedPayment(source.paymentId(), source.callbackUrl(), null, now, now.plusSeconds(delaySeconds));
    }
}
