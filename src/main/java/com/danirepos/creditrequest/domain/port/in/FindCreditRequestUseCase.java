package com.danirepos.creditrequest.domain.port.in;

import com.danirepos.creditrequest.domain.model.CreditRequest;

import java.util.UUID;

public interface FindCreditRequestUseCase {
    CreditRequest getById(UUID id);
}
