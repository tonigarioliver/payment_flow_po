# payment-service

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
├── controller/    — REST endpoints
├── service/       — Business logic
├── scheduler/     — Scheduled payment processing
├── client/        — HTTP Interface Client for callbacks
├── queue/         — ConcurrentLinkedQueue wrapper
├── state/         — Cyclic state machine
├── converter/     — Spring Converter implementations
├── config/        — Configuration classes
└── model/         — Internal domain models
```
