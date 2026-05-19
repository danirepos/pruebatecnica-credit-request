package com.danirepos.creditrequest.domain.model;

import java.util.Set;

public enum RequestStatus {
    CREATED,
    UNDER_REVIEW,
    APPROVED,
    REJECTED,
    CANCELLED;

    public boolean canTransitionTo(RequestStatus nextStatus) {
        if (this == CREATED) {
            return Set.of(UNDER_REVIEW, CANCELLED).contains(nextStatus);
        }
        if (this == UNDER_REVIEW) {
            return Set.of(APPROVED, REJECTED, CANCELLED).contains(nextStatus);
        }
        return false;
    }

    public boolean isTerminal() {
        return this == APPROVED || this == REJECTED || this == CANCELLED;
    }
}
