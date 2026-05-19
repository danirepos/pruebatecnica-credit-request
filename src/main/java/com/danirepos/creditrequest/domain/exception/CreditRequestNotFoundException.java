package com.danirepos.creditrequest.domain.exception;

import java.util.UUID;

public class CreditRequestNotFoundException extends RuntimeException {

    public CreditRequestNotFoundException(UUID id) {
        super("Credit request not found: " + id);
    }
}
