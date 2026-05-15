# payment-executor-service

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
├── controller/    — REST endpoints (payment + callback)
├── service/       — Orchestration and callback processing
├── repository/    — Spring Data JPA repositories
├── entity/        — JPA entities
├── client/        — HTTP Interface Client for payment-service
├── converter/     — Spring Converter implementations
├── config/        — Configuration classes
└── dto/           — Response DTOs
```
