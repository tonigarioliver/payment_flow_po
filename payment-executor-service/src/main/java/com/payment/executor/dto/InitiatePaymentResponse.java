package com.payment.executor.dto;

public record InitiatePaymentResponse(String paymentId, String status, String message) {}
