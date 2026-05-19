package com.danirepos.creditrequest.domain.port.in;

import com.danirepos.creditrequest.domain.model.CreditRequest;

public record RegisterCreditRequestResult(
        CreditRequest creditRequest,
        boolean idempotentReplay
) {
}
