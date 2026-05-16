package com.payment.service.service;

import com.payment.commons.dto.PaymentCallbackRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * Sends payment callbacks to dynamic URLs using a shared RestClient bean.
 * Each call runs on a Virtual Thread via @Async, ensuring non-blocking execution.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentCallbackService {

    private final RestClient restClient;

    /**
     * Sends an HTTP POST callback to the given dynamic URL asynchronously.
     * Runs on a Virtual Thread (see AsyncConfig#virtualThreadExecutor).
     *
     * @param callbackUrl     the full URL of the callback endpoint
     * @param callbackRequest the payload to send
     */
    @Async
    public void sendCallback(final String callbackUrl, final PaymentCallbackRequest callbackRequest) {
        log.info("[CALLBACK] Sending | paymentId={} | status={} | url={}",
                callbackRequest.paymentId(), callbackRequest.status(), callbackUrl);

        try {
            this.restClient.post()
                    .uri(callbackUrl)
                    .body(callbackRequest)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (_, res) ->
                            log.error("[CALLBACK] Client error | paymentId={} | httpStatus={} | body={}",
                                    callbackRequest.paymentId(), res.getStatusCode(),
                                    new String(res.getBody().readAllBytes()))
                    )
                    .onStatus(HttpStatusCode::is5xxServerError, (_, res) ->
                            log.error("[CALLBACK] Server error | paymentId={} | httpStatus={} | body={}",
                                    callbackRequest.paymentId(), res.getStatusCode(),
                                    new String(res.getBody().readAllBytes()))
                    )
                    .toBodilessEntity();

            log.info("[CALLBACK] Sent successfully | paymentId={} | status={}",
                    callbackRequest.paymentId(), callbackRequest.status());
        } catch (final Exception e) {
            log.error("[CALLBACK] FAILED (no response) | paymentId={} | error={}",
                    callbackRequest.paymentId(), e.getMessage(), e);
        }
    }
}
