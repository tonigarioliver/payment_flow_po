package com.payment.service.model;

import com.payment.commons.enums.PaymentScenarioType;

import java.time.Instant;

/**
 * Represents a payment queued for delayed asynchronous processing.
 * Immutable record — use withScenarioType() to produce a new instance with the scenario set.
 */
public record QueuedPayment(
        String paymentId,
        String callbackUrl,
        PaymentScenarioType scenarioType,
        Instant enqueuedAt,
        Instant availableAt
) {

    public boolean isAvailableForProcessing() {
        return Instant.now().isAfter(availableAt);
    }

    /** Returns a new QueuedPayment with the given scenarioType, preserving all other fields. */
    public QueuedPayment withScenarioType(final PaymentScenarioType type) {
        return new QueuedPayment(paymentId, callbackUrl, type, enqueuedAt, availableAt);
    }
}
