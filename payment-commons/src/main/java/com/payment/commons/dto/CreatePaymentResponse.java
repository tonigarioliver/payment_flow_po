package com.payment.commons.dto;

public record CreatePaymentResponse(String paymentId, boolean accepted, String message) {}
