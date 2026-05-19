package com.danirepos.creditrequest.domain.port.out;

import com.danirepos.creditrequest.domain.model.CreditRequest;
import com.danirepos.creditrequest.domain.model.CreditRequestFilters;
import com.danirepos.creditrequest.domain.model.PageCriteria;
import com.danirepos.creditrequest.domain.model.PagedResult;

import java.util.Optional;
import java.util.UUID;

public interface CreditRequestRepository {
    CreditRequest save(CreditRequest creditRequest);

    Optional<CreditRequest> findById(UUID id);

    PagedResult<CreditRequest> findAll(CreditRequestFilters filters, PageCriteria pageCriteria);
}
