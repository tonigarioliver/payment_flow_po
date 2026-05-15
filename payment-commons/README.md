# payment-commons

Shared library module — NOT executable.

## Contents

- **DTOs**: `CreatePaymentRequest`, `CreatePaymentResponse`, `PaymentCallbackRequest`
- **Enums**: `PaymentStatus` (PENDING_CONFIRMATION, SUCCESS, FAILED), `PaymentScenarioType` (SUCCESS, FAILED)

## Package Structure

```
com.payment.commons
├── dto/
│   ├── CreatePaymentRequest
│   ├── CreatePaymentResponse
│   └── PaymentCallbackRequest
└── enums/
    ├── PaymentStatus
    └── PaymentScenarioType
```
