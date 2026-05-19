package com.danirepos.creditrequest.domain.exception;

import com.danirepos.creditrequest.domain.model.RequestStatus;

public class InvalidRequestStatusTransitionException extends RuntimeException {

    public InvalidRequestStatusTransitionException(RequestStatus currentStatus, RequestStatus nextStatus) {
        super("Invalid status transition from " + currentStatus + " to " + nextStatus);
    }
}
