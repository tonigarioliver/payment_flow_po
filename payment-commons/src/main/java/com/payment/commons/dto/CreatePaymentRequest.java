package com.payment.commons.dto;

import jakarta.validation.constraints.NotBlank;

public record CreatePaymentRequest(
        @NotBlank(message = "paymentId is required") String paymentId,
        @NotBlank(message = "callbackUrl is required") String callbackUrl
) {}
