# Payment Flow — Asynchronous Payment Integration PoC

**Java version required: 25 (see parent pom.xml)**

## Architecture

```
┌─────────────────────────┐         ┌─────────────────────────┐
│ payment-executor-service│         │    payment-service      │
│       (port 8081)       │         │      (port 8080)        │
│                         │         │                         │
│  ┌───────────────────┐  │  POST   │  ┌───────────────────┐  │
│  │ PaymentController │──┼────────►│  │ PaymentController │  │
│  └───────────────────┘  │/payments│  └───────┬───────────┘  │
│           │              │         │          │              │
│  ┌────────▼──────────┐  │         │  ┌───────▼───────────┐  │
│  │ Orchestration Svc │  │         │  │ State Machine     │  │
│  │  (@Transactional) │  │         │  │ (cyclic 3-state)  │  │
│  └────────┬──────────┘  │         │  └───────┬───────────┘  │
│           │              │         │          │              │
│  ┌────────▼──────────┐  │         │  ┌───────▼───────────┐  │
│  │  H2 Database      │  │         │  │ In-Memory Queue   │  │
│  │ (payment_attempt) │  │         │  │ (ConcurrentQueue) │  │
│  └───────────────────┘  │         │  └───────┬───────────┘  │
│                         │         │          │              │
│  ┌───────────────────┐  │ POST    │  ┌───────▼───────────┐  │
│  │CallbackController │◄─┼────────┤  │ Scheduler (10s)   │  │
│  └───────────────────┘  │callback │  └───────────────────┘  │
└─────────────────────────┘         └─────────────────────────┘
```

## Async Flow

1. **Initiate Payment**: `POST /payments/initiate` on executor service
2. **Transaction**: Persist `PaymentAttempt` + call payment-service in single TX
3. **State Machine**: Cyclic behavior (REJECT → ACCEPT+SUCCESS → ACCEPT+FAIL → repeat)
4. **Queue**: Accepted payments enqueued with 10-second TTL delay
5. **Scheduler**: Every 10s, processes expired queue entries
6. **Callback**: Scheduler sends HTTP callback to executor service
7. **Update**: Executor service updates final payment status

## Stateful Failure Simulation (Cyclic State Machine)

| Request # | State Machine     | HTTP Response | Callback    |
|-----------|-------------------|---------------|-------------|
| 1         | REJECT            | 503           | None        |
| 2         | ACCEPT_SUCCESS    | 200           | SUCCESS     |
| 3         | ACCEPT_FAIL       | 200           | FAILED      |
| 4         | Cycle restarts    | 503           | None        |

## Transactional Behavior

- **503 scenario**: TX rolls back — no database insert committed
- **Accepted scenario**: TX commits — entity persisted as `PENDING_CONFIRMATION`
- HTTP call happens **inside** the `@Transactional` boundary

## TTL / Delayed Processing

- Each queued payment has `availableAt = now + 10 seconds`
- Scheduler only processes payments after TTL expires
- Prevents race conditions where callback arrives before TX commit

## Docker Usage

```bash
# Build and start all services
docker compose up --build

# Stop services
docker compose down
```

## Docker Healthcheck and Actuator

- Services use a Docker healthcheck based on `curl` to the `/actuator/health` endpoint.
- The final image must have `curl` installed (already included in the current build).
- The `/actuator/health` endpoint is exposed by Spring Boot Actuator and lets Docker know when the service is ready.

## H2 Console Access

- The `payment-executor-service` module exposes the H2 console at `http://localhost:8081/h2-console`.
- Remote access is enabled with the property `spring.h2.console.settings.web-allow-others: true`.

## Troubleshooting

- **Unhealthy containers:**
  - Make sure the image has `curl` installed.
  - Ensure `/actuator/health` is exposed and accessible.
  - Check that the healthcheck in `docker-compose.yml` uses the correct format (`CMD`, not `CMD-SHELL`).
- **H2 Console rejects connections:**
  - Make sure `web-allow-others: true` is set in the configuration.
  - Access from `http://localhost:8081/h2-console`.

## curl Examples

```bash
# Scenario 1: First request → 503, TX rollback
curl -s -X POST http://localhost:8081/payments/initiate | jq .

# Scenario 2: Second request → accepted, later SUCCESS callback
curl -s -X POST http://localhost:8081/payments/initiate | jq .

# Scenario 3: Third request → accepted, later FAILED callback
curl -s -X POST http://localhost:8081/payments/initiate | jq .

# List all payment attempts
curl -s http://localhost:8081/payments | jq .

# Wait ~15 seconds for callbacks, then check again
sleep 15
curl -s http://localhost:8081/payments | jq .
```

## Modules

| Module                    | Type       | Port | Description                      |
|---------------------------|------------|------|----------------------------------|
| `payment-commons`         | Library    | —    | Shared DTOs, enums, constants    |
| `payment-service`         | Executable | 8080 | Unreliable payment provider sim  |
| `payment-executor-service`| Executable | 8081 | Internal business orchestrator   |

## Technologies

- Java 25 / Spring Boot 4.0.6
- Spring Web, Data JPA, Validation, Scheduling
- Spring HTTP Interface Clients (RestClient-based)
- Spring ConversionService
- H2 Database (in-memory)
- Lombok + SLF4J
- Docker + Docker Compose
