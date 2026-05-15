package com.payment.service.queue;

import com.payment.service.model.QueuedPayment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Thread-safe in-memory queue for delayed payment processing.
 * Uses ConcurrentLinkedQueue for lock-free concurrent access.
 * Returns immutable snapshots from drainExpired() to prevent external mutation.
 */
@Slf4j
@Component
public class PaymentInMemoryQueueService {

    private final ConcurrentLinkedQueue<QueuedPayment> queue = new ConcurrentLinkedQueue<>();

    /**
     * Enqueues a payment for delayed processing.
     */
    public void enqueue(final QueuedPayment payment) {
        queue.add(payment);
        log.info("[QUEUE] Enqueued payment={} | scenarioType={} | availableAt={} | queueSize={}",
                payment.paymentId(), payment.scenarioType(), payment.availableAt(), queue.size());
    }

    /**
     * Drains all payments whose TTL has expired (availableAt is in the past).
     * Non-expired entries are re-enqueued untouched.
     * Returns an unmodifiable snapshot of the expired entries.
     */
    public List<QueuedPayment> drainExpired() {
        var expired = new ArrayList<QueuedPayment>();
        var remaining = new ArrayList<QueuedPayment>();

        QueuedPayment payment;
        while ((payment = queue.poll()) != null) {
            if (payment.isAvailableForProcessing()) {
                expired.add(payment);
                log.info("[QUEUE] Payment={} TTL expired, ready for processing", payment.paymentId());
            } else {
                remaining.add(payment);
                log.debug("[QUEUE] Payment={} TTL not expired, re-queuing | availableAt={}",
                        payment.paymentId(), payment.availableAt());
            }
        }

        remaining.forEach(queue::add);

        if (!expired.isEmpty()) {
            log.info("[QUEUE] Drained {} expired payments | {} remaining in queue",
                    expired.size(), remaining.size());
        }

        return List.copyOf(expired);
    }

    public int size() {
        return queue.size();
    }
}
