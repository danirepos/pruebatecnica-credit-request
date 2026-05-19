package com.danirepos.creditrequest.domain.port.in;

import com.danirepos.creditrequest.domain.model.CreditRequest;

import java.util.UUID;

public interface UpdateCreditRequestStatusUseCase {
    CreditRequest changeStatus(UUID id, UpdateCreditRequestStatusCommand command);
}
