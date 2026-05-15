package com.payment.executor.dto;

public record PaymentAttemptResponse(
        Long id,
        String paymentId,
        String status,
        boolean callbackReceived,
        String errorMessage,
        String createdAt,
        String updatedAt
) {}
