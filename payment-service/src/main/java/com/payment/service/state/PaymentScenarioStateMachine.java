package com.payment.service.state;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe cyclic state machine that determines payment processing behavior.
 * <p>
 * Cycle (deterministic, repeating):
 * Request 1 → REJECT        (HTTP 503, payment not enqueued)
 * Request 2 → ACCEPT_SUCCESS (enqueue, scheduler sends SUCCESS callback)
 * Request 3 → ACCEPT_FAIL   (enqueue, scheduler sends FAILED callback)
 * Request 4 → cycle restarts from REJECT
 * <p>
 * Uses AtomicInteger for lock-free, thread-safe atomic transitions.
 */
@Slf4j
@Component
public class PaymentScenarioStateMachine {

    private static final ScenarioState[] CYCLE = ScenarioState.values();

    private final AtomicInteger counter = new AtomicInteger(0);

    /**
     * Atomically advances to the next state and returns it.
     */
    public ScenarioState nextState() {
        final int requestNumber = this.counter.getAndIncrement();
        final ScenarioState state = CYCLE[requestNumber % CYCLE.length];

        log.info("[STATE-MACHINE] Request #{} → state={} | accepted={} | cycle_position={}",
                requestNumber + 1, state, state.isAccepted(), (requestNumber % CYCLE.length) + 1);

        return state;
    }

    /**
     * Returns the current counter value (for monitoring/logging).
     */
    public int getRequestCount() {
        return this.counter.get();
    }
}
