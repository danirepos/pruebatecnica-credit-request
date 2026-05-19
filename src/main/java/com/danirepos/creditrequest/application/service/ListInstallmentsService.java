package com.danirepos.creditrequest.application.service;

import com.danirepos.creditrequest.domain.exception.CreditRequestNotFoundException;
import com.danirepos.creditrequest.domain.model.Installment;
import com.danirepos.creditrequest.domain.port.in.ListInstallmentsUseCase;
import com.danirepos.creditrequest.domain.port.out.CreditRequestRepository;
import com.danirepos.creditrequest.domain.port.out.InstallmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListInstallmentsService implements ListInstallmentsUseCase {

    private final CreditRequestRepository creditRequestRepository;
    private final InstallmentRepository installmentRepository;

    public ListInstallmentsService(
            CreditRequestRepository creditRequestRepository,
            InstallmentRepository installmentRepository
    ) {
        this.creditRequestRepository = creditRequestRepository;
        this.installmentRepository = installmentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Installment> listInstallments(UUID requestId) {
        creditRequestRepository.findById(requestId)
                .orElseThrow(() -> new CreditRequestNotFoundException(requestId));
        return installmentRepository.findByRequestId(requestId);
    }
}
