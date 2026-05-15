package com.payment.executor.controller;

import com.payment.executor.dto.InitiatePaymentResponse;
import com.payment.executor.dto.PaymentAttemptResponse;
import com.payment.executor.repository.PaymentAttemptRepository;
import com.payment.executor.service.PaymentOrchestrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.ConversionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentOrchestrationService orchestrationService;
    private final PaymentAttemptRepository paymentAttemptRepository;
    private final ConversionService conversionService;

    @PostMapping("/initiate")
    public ResponseEntity<InitiatePaymentResponse> initiatePayment() {
        log.info("[CONTROLLER] POST /payments/initiate — starting payment initiation");

        try {
            final var response = orchestrationService.initiatePayment();
            log.info("[CONTROLLER] Payment initiated successfully | paymentId={}", response.paymentId());
            return ResponseEntity.ok(response);

        } catch (final RuntimeException e) {
            log.error("[CONTROLLER] Payment initiation FAILED | error={} | transaction rolled back", e.getMessage());
            final var errorResponse = new InitiatePaymentResponse(null, "FAILED",
                    "Payment service unavailable: " + e.getMessage());
            return ResponseEntity.status(503).body(errorResponse);
        }
    }

    @GetMapping
    public ResponseEntity<List<PaymentAttemptResponse>> listPayments() {
        log.info("[CONTROLLER] GET /payments — listing all payment attempts");

        final var responses = paymentAttemptRepository.findAll().stream()
                .map(attempt -> conversionService.convert(attempt, PaymentAttemptResponse.class))
                .toList();

        log.info("[CONTROLLER] Returning {} payment attempts", responses.size());
        return ResponseEntity.ok(responses);
    }
}
