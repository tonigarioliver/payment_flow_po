# payment-executor-service

**Java version required: 25 (see parent pom.xml)**

Internal business application that initiates and tracks payments.

## APIs

### POST /payments/initiate

Initiates a new payment. Creates a `PaymentAttempt` entity and calls the external payment-service within a single transaction.

**Response (accepted):** HTTP 200
```json
{
  "paymentId": "uuid",
  "status": "PENDING_CONFIRMATION",
  "message": "Payment initiated and awaiting callback"
}
```

**Response (provider unavailable):** HTTP 503
```json
{
  "status": "FAILED",
  "message": "Payment service unavailable: ..."
}
```

### GET /payments

Lists all payment attempts with their current status.

### POST /callbacks/payments

Receives callbacks from payment-service. Updates the payment attempt status.

**Request:**
```json
{
  "paymentId": "uuid",
  "status": "SUCCESS"
}
```

## Internal Flow

1. Generate UUID → persist `PaymentAttempt` (PENDING_CONFIRMATION) → call payment-service
2. If 503: exception → TX rollback → no record persisted
3. If accepted: TX commits → record persisted
4. Later: callback arrives → update status to SUCCESS/FAILED

## Package Structure

```
com.payment.executor
├── client/
├── config/
├── controller/
├── converter/
├── dto/
├── entity/
├── repository/
├── service/
└── PaymentExecutorServiceApplication.java
```

## H2 Console and Healthcheck

- The H2 console is available at `http://localhost:8081/h2-console`.
- Remote access is enabled with `spring.h2.console.settings.web-allow-others: true`.
- The `/actuator/health` endpoint is exposed and used by Docker to check service health.
- The final image must have `curl` installed for the healthcheck to work.

## Troubleshooting

- If the container appears as `unhealthy`, check that `/actuator/health` responds correctly and that `curl` is available in the image.
- If the H2 console rejects connections, ensure `web-allow-others: true` is set and access from `http://localhost:8081/h2-console`.
