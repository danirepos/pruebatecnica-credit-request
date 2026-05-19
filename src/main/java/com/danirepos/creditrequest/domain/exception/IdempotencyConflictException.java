package com.danirepos.creditrequest.domain.exception;

public class IdempotencyConflictException extends RuntimeException {

    public IdempotencyConflictException(String key) {
        super("Idempotency key already exists with a different request payload: " + key);
    }
}
