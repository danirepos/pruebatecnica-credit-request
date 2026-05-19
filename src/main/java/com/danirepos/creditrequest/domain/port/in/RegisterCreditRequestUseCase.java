package com.danirepos.creditrequest.domain.port.in;

public interface RegisterCreditRequestUseCase {
    RegisterCreditRequestResult register(RegisterCreditRequestCommand command, String idempotencyKey);
}
