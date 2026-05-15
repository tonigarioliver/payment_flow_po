package com.payment.executor.converter;

import com.payment.executor.dto.PaymentAttemptResponse;
import com.payment.executor.entity.PaymentAttempt;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

/**
 * Converts a PaymentAttempt entity to an immutable PaymentAttemptResponse record.
 */
@Component
public class PaymentAttemptToResponseConverter implements Converter<PaymentAttempt, PaymentAttemptResponse> {

    @Override
    public PaymentAttemptResponse convert(final PaymentAttempt source) {
        return new PaymentAttemptResponse(
                source.getId(),
                source.getPaymentId(),
                source.getStatus().name(),
                source.isCallbackReceived(),
                source.getErrorMessage(),
                source.getCreatedAt() != null ? source.getCreatedAt().toString() : null,
                source.getUpdatedAt() != null ? source.getUpdatedAt().toString() : null
        );
    }
}
