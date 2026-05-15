package com.payment.service.model;

public record PaymentProcessingResult(String paymentId, boolean accepted, String message) {}
