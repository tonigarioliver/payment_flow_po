package com.payment.service.model.exception;

/**
 * Thrown when the payment provider rejects the request (503 scenario).
 * Handled globally by GlobalExceptionHandler → HTTP 503.
 */
public class PaymentServiceUnavailableException extends RuntimeException {

    public PaymentServiceUnavailableException(final String paymentId) {
        super("Service temporarily unavailable — provider rejection for paymentId: " + paymentId);
    }
}

