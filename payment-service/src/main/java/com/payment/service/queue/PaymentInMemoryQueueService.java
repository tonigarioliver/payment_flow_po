package com.payment.service.queue;

import com.payment.service.model.QueuedPayment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.DelayQueue;
import java.util.stream.Stream;

/**
 * Thread-safe in-memory queue for delayed payment processing.
 * Uses DelayQueue for atomic enqueue/dequeue with native TTL support.
 * poll() only returns expired payments — non-expired entries are never touched.
 */
@Slf4j
@Component
public class PaymentInMemoryQueueService {

    private final DelayQueue<QueuedPayment> queue = new DelayQueue<>();

    /**
     * Atomically enqueues a payment for delayed processing.
     */
    public void enqueue(final QueuedPayment payment) {
        this.queue.put(payment);
        log.info("[QUEUE] Enqueued payment={} | scenarioType={} | availableAt={} | queueSize={}",
                payment.paymentId(), payment.scenarioType(), payment.availableAt(), this.queue.size());
    }

    /**
     * Atomically drains all payments whose TTL has expired.
     * Non-expired entries are never moved or touched.
     * Returns an unmodifiable snapshot of the expired entries.
     */
    public List<QueuedPayment> drainExpired() {

        final List<QueuedPayment> expired = Stream.generate(this.queue::poll)
                .takeWhile(Objects::nonNull)
                .toList();


        if (!expired.isEmpty()) {
            log.info("[QUEUE] Drained {} expired payments | {} remaining in queue",
                    expired.size(), this.queue.size());
        }

        return expired;
    }

    public int size() {
        return this.queue.size();
    }
}