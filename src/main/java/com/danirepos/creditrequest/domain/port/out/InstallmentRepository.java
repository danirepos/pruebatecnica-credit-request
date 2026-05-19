package com.danirepos.creditrequest.domain.port.out;

import com.danirepos.creditrequest.domain.model.Installment;

import java.util.List;
import java.util.UUID;

public interface InstallmentRepository {
    List<Installment> saveAll(List<Installment> installments);

    List<Installment> findByRequestId(UUID requestId);

    boolean existsByRequestId(UUID requestId);
}
