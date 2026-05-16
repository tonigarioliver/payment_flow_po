package com.payment.service.controller;

import com.payment.commons.dto.CreatePaymentResponse;
import com.payment.service.model.exception.PaymentServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Centralized HTTP error mapping for payment-service exceptions.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PaymentServiceUnavailableException.class)
    public ResponseEntity<CreatePaymentResponse> handleServiceUnavailable(final PaymentServiceUnavailableException ex) {
        log.warn("[GLOBAL-HANDLER] 503 Service Unavailable | {}", ex.getMessage());
        final var body = new CreatePaymentResponse(null, false, ex.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }
}

