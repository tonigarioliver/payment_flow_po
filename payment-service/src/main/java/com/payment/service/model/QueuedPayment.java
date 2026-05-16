package com.payment.service.model;

import com.payment.commons.enums.PaymentScenarioType;

import java.time.Instant;
import java.util.concurrent.Delayed;
import java.util.concurrent.TimeUnit;

/**
 * Represents a payment queued for delayed asynchronous processing.
 * Implements Delayed to support native TTL-based extraction via DelayQueue.
 * Immutable record — use withScenarioType() to produce a new instance with the scenario set.
 */
public record QueuedPayment(
        String paymentId,
        String callbackUrl,
        PaymentScenarioType scenarioType,
        Instant enqueuedAt,
        Instant availableAt
) implements Delayed {

    @Override
    public long getDelay(final TimeUnit unit) {
        final long nowNanos = System.currentTimeMillis() * 1_000_000L;
        final long availableNanos = this.availableAt.toEpochMilli() * 1_000_000L
                + this.availableAt.getNano() % 1_000_000;
        return unit.convert(availableNanos - nowNanos, TimeUnit.NANOSECONDS);
    }

    @Override
    public int compareTo(final Delayed other) {
        return Long.compare(
                this.getDelay(TimeUnit.NANOSECONDS),
                other.getDelay(TimeUnit.NANOSECONDS)
        );
    }
    
}