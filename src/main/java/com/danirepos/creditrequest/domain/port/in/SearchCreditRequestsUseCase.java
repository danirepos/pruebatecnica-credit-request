package com.danirepos.creditrequest.domain.port.in;

import com.danirepos.creditrequest.domain.model.CreditRequest;
import com.danirepos.creditrequest.domain.model.CreditRequestFilters;
import com.danirepos.creditrequest.domain.model.PageCriteria;
import com.danirepos.creditrequest.domain.model.PagedResult;

public interface SearchCreditRequestsUseCase {
    PagedResult<CreditRequest> list(CreditRequestFilters filters, PageCriteria pageCriteria);
}
