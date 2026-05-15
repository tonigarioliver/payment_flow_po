package com.payment.executor.service;

import com.payment.commons.dto.PaymentCallbackRequest;
import com.payment.commons.enums.PaymentStatus;
import com.payment.executor.entity.PaymentAttempt;
import com.payment.executor.repository.PaymentAttemptRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles incoming payment callbacks from payment-service.
 * Updates the final payment state based on callback status.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CallbackService {

    private final PaymentAttemptRepository paymentAttemptRepository;

    @Transactional
    public void processCallback(final PaymentCallbackRequest callbackRequest) {
        log.info("[CALLBACK] Processing callback | paymentId={} | status={}",
                callbackRequest.paymentId(), callbackRequest.status());

        final var optionalAttempt = paymentAttemptRepository.findByPaymentId(callbackRequest.paymentId());

        if (optionalAttempt.isEmpty()) {
            log.warn("[CALLBACK] No PaymentAttempt found for paymentId={} — ignoring callback",
                    callbackRequest.paymentId());
            return;
        }

        final var attempt = optionalAttempt.get();
        final var previousStatus = attempt.getStatus();

        attempt.setStatus(callbackRequest.status());
        attempt.setCallbackReceived(true);

        if (callbackRequest.status() == PaymentStatus.FAILED) {
            attempt.setErrorMessage("Payment failed as reported by payment provider");
        }

        paymentAttemptRepository.save(attempt);

        log.info("[CALLBACK] PaymentAttempt updated | paymentId={} | previousStatus={} | newStatus={} | callbackReceived=true",
                callbackRequest.paymentId(), previousStatus, callbackRequest.status());
    }
}
