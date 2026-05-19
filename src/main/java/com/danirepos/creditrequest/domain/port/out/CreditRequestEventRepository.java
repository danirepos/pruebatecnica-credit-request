package com.danirepos.creditrequest.domain.port.out;

import com.danirepos.creditrequest.domain.model.CreditRequestEvent;

import java.util.List;
import java.util.UUID;

public interface CreditRequestEventRepository {
    CreditRequestEvent save(CreditRequestEvent event);

    List<CreditRequestEvent> findByRequestId(UUID requestId);
}
