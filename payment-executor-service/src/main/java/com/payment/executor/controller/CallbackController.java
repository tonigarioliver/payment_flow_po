package com.payment.executor.controller;

import com.payment.commons.dto.PaymentCallbackRequest;
import com.payment.executor.service.CallbackService;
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
@RequestMapping("/callbacks")
@RequiredArgsConstructor
public class CallbackController {

    private final CallbackService callbackService;

    @PostMapping("/payments")
    public ResponseEntity<Void> handlePaymentCallback(@Valid @RequestBody final PaymentCallbackRequest request) {
        log.info("[CALLBACK-CONTROLLER] Received POST /callbacks/payments | paymentId={} | status={}",
                request.paymentId(), request.status());

        callbackService.processCallback(request);

        log.info("[CALLBACK-CONTROLLER] Callback processed successfully | paymentId={}", request.paymentId());
        return ResponseEntity.ok().build();
    }
}
