package com.payment.service.state;

/**
 * Represents the deterministic states in the payment scenario cycle.
 * The cycle repeats: REJECT → ACCEPT_SUCCESS → ACCEPT_FAIL → REJECT → ...
 */
public enum ScenarioState {

    REJECT,
    ACCEPT_SUCCESS,
    ACCEPT_FAIL;

    public boolean isAccepted() {
        return this != REJECT;
    }

    public boolean isSuccessOutcome() {
        return this == ACCEPT_SUCCESS;
    }
}
