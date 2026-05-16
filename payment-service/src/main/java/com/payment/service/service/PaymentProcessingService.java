package com.payment.service.service;

import com.payment.commons.dto.CreatePaymentRequest;
import com.payment.commons.dto.CreatePaymentResponse;
import com.payment.commons.enums.PaymentScenarioType;
import com.payment.service.model.exception.PaymentServiceUnavailableException;
import com.payment.service.queue.PaymentInMemoryQueueService;
import com.payment.service.state.PaymentScenarioStateMachine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Core payment processing service.
 * Delegates to the state machine for scenario determination and the queue for async processing.
 * Throws PaymentServiceUnavailableException on rejection — mapped to HTTP 503 by GlobalExceptionHandler.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentProcessingService {

    private final PaymentScenarioStateMachine stateMachine;
    private final PaymentInMemoryQueueService queueService;
    private final CreateQueuedPaymentService createQueuedPaymentService;

    /**
     * Processes an incoming payment request.
     * Returns a CreatePaymentResponse on acceptance, throws on rejection.
     */
    public CreatePaymentResponse processPayment(final CreatePaymentRequest request) {
        log.info("[PAYMENT-SERVICE] Processing payment request | paymentId={}", request.paymentId());

        final var state = this.stateMachine.nextState();

        if (!state.isAccepted()) {
            log.warn("[PAYMENT-SERVICE] Payment REJECTED (503 scenario) | paymentId={} | state={}",
                    request.paymentId(), state);
            throw new PaymentServiceUnavailableException(request.paymentId());
        }

        final var scenarioType = state.isSuccessOutcome() ? PaymentScenarioType.SUCCESS : PaymentScenarioType.FAILED;
        final var queuedPayment = this.createQueuedPaymentService.create(request, scenarioType);

        this.queueService.enqueue(queuedPayment);

        log.info("[PAYMENT-SERVICE] Payment ACCEPTED and enqueued | paymentId={} | scenarioType={} | availableAt={}",
                request.paymentId(), scenarioType, queuedPayment.availableAt());

        return new CreatePaymentResponse(request.paymentId(), true, "Payment accepted and queued for processing");
    }
}
