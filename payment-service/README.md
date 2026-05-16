# payment-service

**Java version required: 25 (see parent pom.xml)**

Simulates an unreliable external payment provider.

## API

### POST /payments

Accepts or rejects payments based on a cyclic state machine.

**Request:**
```json
{
  "paymentId": "uuid",
  "callbackUrl": "http://payment-executor-service:8081/callbacks/payments"
}
```

**Response (accepted):** HTTP 200
```json
{
  "paymentId": "uuid",
  "accepted": true,
  "message": "Payment accepted and queued for processing"
}
```

**Response (rejected):** HTTP 503
```json
{
  "paymentId": "uuid",
  "accepted": false,
  "message": "Service temporarily unavailable"
}
```

## Internal Flow

1. Request arrives at `PaymentController`
2. `PaymentProcessingService` queries `PaymentScenarioStateMachine` for next state
3. If REJECT → return 503
4. If ACCEPT → convert to `QueuedPayment` via ConversionService, enqueue with TTL
5. Scheduler polls queue every 10s, processes expired entries
6. Sends HTTP callback with SUCCESS or FAILED status

## Package Structure

```
com.payment.service
├── config/
│   └── RestClientConfig.java
├── controller/
│   ├── GlobalExceptionHandler.java
│   └── PaymentController.java
├── model/
│   ├── PaymentProcessingResult.java
│   ├── QueuedPayment.java
│   └── exception/
│       └── PaymentServiceUnavailableException.java
├── queue/
│   └── PaymentInMemoryQueueService.java
├── scheduler/
│   └── PaymentProcessingScheduler.java
├── service/
├── state/
│   ├── PaymentScenarioStateMachine.java
│   └── ScenarioState.java
└── PaymentServiceApplication.java
```

## Healthcheck and Actuator

- The `/actuator/health` endpoint is exposed by Spring Boot Actuator and used by Docker to check service health.
- The final image must have `curl` installed for the healthcheck to work.

## Troubleshooting

- If the container appears as `unhealthy`, check that `/actuator/health` responds correctly and that `curl` is available in the image.
