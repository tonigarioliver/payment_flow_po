package com.payment.executor.service;

import com.payment.commons.dto.CreatePaymentRequest;
import com.payment.commons.enums.PaymentStatus;
import com.payment.executor.client.PaymentServiceClient;
import com.payment.executor.dto.InitiatePaymentResponse;
import com.payment.executor.entity.PaymentAttempt;
import com.payment.executor.repository.PaymentAttemptRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Orchestrates payment initiation within a single transactional boundary.
 *
 * The HTTP call to payment-service happens INSIDE the transaction:
 * - If payment-service returns 503 → exception propagates → transaction rolls back → NO database insert
 * - If payment-service accepts → transaction commits → entity persisted as PENDING_CONFIRMATION
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentOrchestrationService {

    private final PaymentAttemptRepository paymentAttemptRepository;
    private final PaymentServiceClient paymentServiceClient;

    @Value("${payment.callback.url}")
    private String callbackUrl;

    @Transactional
    public InitiatePaymentResponse initiatePayment() {
        final var paymentId = UUID.randomUUID().toString();
        log.info("[ORCHESTRATION] Initiating payment | paymentId={}", paymentId);

        final var attempt = PaymentAttempt.builder()
                .paymentId(paymentId)
                .status(PaymentStatus.PENDING_CONFIRMATION)
                .callbackReceived(false)
                .build();

        paymentAttemptRepository.save(attempt);
        log.info("[ORCHESTRATION] PaymentAttempt persisted | paymentId={} | status={}",
                paymentId, attempt.getStatus());

        final var request = new CreatePaymentRequest(paymentId, callbackUrl);
        log.info("[ORCHESTRATION] Calling payment-service | paymentId={} | callbackUrl={}", paymentId, callbackUrl);

        try {
            final var response = paymentServiceClient.createPayment(request);
            log.info("[ORCHESTRATION] Payment-service responded | paymentId={} | accepted={} | message={}",
                    paymentId, response.accepted(), response.message());

            return new InitiatePaymentResponse(paymentId, PaymentStatus.PENDING_CONFIRMATION.name(),
                    "Payment initiated and awaiting callback");

        } catch (final Exception e) {
            log.error("[ORCHESTRATION] Payment-service call FAILED | paymentId={} | error={} | TRANSACTION WILL ROLL BACK",
                    paymentId, e.getMessage());
            throw new RuntimeException("Payment service unavailable: " + e.getMessage(), e);
        }
    }
}
