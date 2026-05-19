package com.danirepos.creditrequest.application.service;

import com.danirepos.creditrequest.domain.model.CreditRequest;
import com.danirepos.creditrequest.domain.model.CreditRequestFilters;
import com.danirepos.creditrequest.domain.model.PageCriteria;
import com.danirepos.creditrequest.domain.model.PagedResult;
import com.danirepos.creditrequest.domain.port.in.SearchCreditRequestsUseCase;
import com.danirepos.creditrequest.domain.port.out.CreditRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchCreditRequestsService implements SearchCreditRequestsUseCase {

    private final CreditRequestRepository creditRequestRepository;

    public SearchCreditRequestsService(CreditRequestRepository creditRequestRepository) {
        this.creditRequestRepository = creditRequestRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<CreditRequest> list(CreditRequestFilters filters, PageCriteria pageCriteria) {
        return creditRequestRepository.findAll(filters, pageCriteria);
    }
}
