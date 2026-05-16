# payment-commons

**Java version required: 25 (see parent pom.xml)**

Shared library module — NOT executable.

## Contents

- **DTOs**: `CreatePaymentRequest`, `CreatePaymentResponse`, `PaymentCallbackRequest`
- **Enums**: `PaymentStatus` (PENDING_CONFIRMATION, SUCCESS, FAILED), `PaymentScenarioType` (SUCCESS, FAILED)

## Package Structure

```
com.payment.commons
├── dto/
│   ├── CreatePaymentRequest.java
│   ├── CreatePaymentResponse.java
│   └── PaymentCallbackRequest.java
└── enums/
    ├── PaymentScenarioType.java
    └── PaymentStatus.java
```

## Notas

- Este módulo es solo una librería, pero requiere Java 25 y es compartido por los servicios principales (Spring Boot 4.0.6).
