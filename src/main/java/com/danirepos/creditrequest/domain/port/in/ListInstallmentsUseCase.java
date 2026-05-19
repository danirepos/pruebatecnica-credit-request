package com.danirepos.creditrequest.domain.port.in;

import com.danirepos.creditrequest.domain.model.Installment;

import java.util.List;
import java.util.UUID;

public interface ListInstallmentsUseCase {
    List<Installment> listInstallments(UUID requestId);
}
