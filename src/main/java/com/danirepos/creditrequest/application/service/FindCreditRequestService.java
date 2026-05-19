package com.danirepos.creditrequest.application.service;

import com.danirepos.creditrequest.domain.exception.CreditRequestNotFoundException;
import com.danirepos.creditrequest.domain.model.CreditRequest;
import com.danirepos.creditrequest.domain.port.in.FindCreditRequestUseCase;
import com.danirepos.creditrequest.domain.port.out.CreditRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class FindCreditRequestService implements FindCreditRequestUseCase {

    private final CreditRequestRepository creditRequestRepository;

    public FindCreditRequestService(CreditRequestRepository creditRequestRepository) {
        this.creditRequestRepository = creditRequestRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CreditRequest getById(UUID id) {
        return creditRequestRepository.findById(id)
                .orElseThrow(() -> new CreditRequestNotFoundException(id));
    }
}
