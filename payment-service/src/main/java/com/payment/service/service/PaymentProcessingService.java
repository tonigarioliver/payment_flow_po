package com.payment.service.service;

import com.payment.commons.dto.CreatePaymentRequest;
import com.payment.commons.enums.PaymentScenarioType;
import com.payment.service.model.PaymentProcessingResult;
import com.payment.service.model.QueuedPayment;
import com.payment.service.queue.PaymentInMemoryQueueService;
import com.payment.service.state.PaymentScenarioStateMachine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.ConversionService;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * Core payment processing service.
 * Delegates to the state machine for scenario determination and the queue for async processing.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentProcessingService {

    private final PaymentScenarioStateMachine stateMachine;
    private final PaymentInMemoryQueueService queueService;
    private final ConversionService conversionService;

    /**
     * Processes an incoming payment request.
     * Returns a result indicating acceptance or rejection based on the state machine cycle.
     */
    public PaymentProcessingResult processPayment(final CreatePaymentRequest request) {
        log.info("[PAYMENT-SERVICE] Processing payment request | paymentId={}", request.paymentId());

        final var state = this.stateMachine.nextState();

        if (!state.isAccepted()) {
            log.warn("[PAYMENT-SERVICE] Payment REJECTED (503 scenario) | paymentId={} | state={}",
                    request.paymentId(), state);
            return new PaymentProcessingResult(request.paymentId(), false,
                    "Service temporarily unavailable — provider rejection");
        }

        // Convert request to queued payment via ConversionService, then attach the scenario type
        final var scenarioType = state.isSuccessOutcome() ? PaymentScenarioType.SUCCESS : PaymentScenarioType.FAILED;
        final var queuedPayment = Objects.requireNonNull(
                this.conversionService.convert(request, QueuedPayment.class),
                "ConversionService returned null for QueuedPayment"
        ).withScenarioType(scenarioType);

        this.queueService.enqueue(queuedPayment);

        log.info("[PAYMENT-SERVICE] Payment ACCEPTED and enqueued | paymentId={} | scenarioType={} | availableAt={}",
                request.paymentId(), scenarioType, queuedPayment.availableAt());

        return new PaymentProcessingResult(request.paymentId(), true,
                "Payment accepted and queued for processing");
    }
}
