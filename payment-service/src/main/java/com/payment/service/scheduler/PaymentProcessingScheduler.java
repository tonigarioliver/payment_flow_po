package com.payment.service.scheduler;

import com.payment.commons.dto.PaymentCallbackRequest;
import com.payment.commons.enums.PaymentScenarioType;
import com.payment.commons.enums.PaymentStatus;
import com.payment.service.client.PaymentCallbackClient;
import com.payment.service.model.QueuedPayment;
import com.payment.service.queue.PaymentInMemoryQueueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduled task that processes expired queued payments and sends HTTP callbacks.
 * Runs every 10 seconds, processing only payments whose TTL has expired.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentProcessingScheduler {

    private final PaymentInMemoryQueueService queueService;
    private final PaymentCallbackClient callbackClient;

    @Scheduled(fixedRateString = "${payment.scheduler.fixed-rate:10000}")
    public void processQueuedPayments() {
        final var queueSize = queueService.size();
        log.info("[SCHEDULER] Tick | queueSize={}", queueSize);

        if (queueSize == 0) {
            log.debug("[SCHEDULER] Queue is empty, nothing to process");
            return;
        }

        final var expiredPayments = queueService.drainExpired();

        if (expiredPayments.isEmpty()) {
            log.info("[SCHEDULER] No expired payments to process (all TTLs still active)");
            return;
        }

        log.info("[SCHEDULER] Processing {} expired payments", expiredPayments.size());
        expiredPayments.forEach(this::processPayment);
    }

    private void processPayment(final QueuedPayment payment) {
        final var callbackStatus = payment.scenarioType() == PaymentScenarioType.SUCCESS
                ? PaymentStatus.SUCCESS
                : PaymentStatus.FAILED;

        final var callbackRequest = new PaymentCallbackRequest(payment.paymentId(), callbackStatus);

        log.info("[SCHEDULER] Sending callback | paymentId={} | status={} | callbackUrl={}",
                payment.paymentId(), callbackStatus, payment.callbackUrl());

        try {
            callbackClient.sendCallback(callbackRequest);
            log.info("[SCHEDULER] Callback sent successfully | paymentId={} | status={}",
                    payment.paymentId(), callbackStatus);
        } catch (final Exception e) {
            log.error("[SCHEDULER] Callback FAILED | paymentId={} | error={}",
                    payment.paymentId(), e.getMessage(), e);
        }
    }
}
