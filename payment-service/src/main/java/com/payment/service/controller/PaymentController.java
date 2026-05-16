package com.payment.service.controller;

import com.payment.commons.dto.CreatePaymentRequest;
import com.payment.commons.dto.CreatePaymentResponse;
import com.payment.service.service.PaymentProcessingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentProcessingService processingService;

    @PostMapping
    public ResponseEntity<CreatePaymentResponse> createPayment(@Valid @RequestBody final CreatePaymentRequest request) {
        log.info("[CONTROLLER] Received POST /payments | paymentId={} | callbackUrl={}",
                request.paymentId(), request.callbackUrl());

        final var response = processingService.processPayment(request);

        log.info("[CONTROLLER] Returning HTTP 202 for paymentId={}", request.paymentId());
        return ResponseEntity.accepted().body(response);
    }
}
