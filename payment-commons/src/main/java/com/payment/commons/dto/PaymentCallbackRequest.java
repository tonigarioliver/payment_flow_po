package com.payment.commons.dto;

import com.payment.commons.enums.PaymentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PaymentCallbackRequest(
        @NotBlank(message = "paymentId is required") String paymentId,
        @NotNull(message = "status is required") PaymentStatus status
) {}
