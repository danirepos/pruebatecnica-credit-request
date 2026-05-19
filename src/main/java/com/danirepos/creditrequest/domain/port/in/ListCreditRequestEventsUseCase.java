package com.danirepos.creditrequest.domain.port.in;

import com.danirepos.creditrequest.domain.model.CreditRequestEvent;

import java.util.List;
import java.util.UUID;

public interface ListCreditRequestEventsUseCase {
    List<CreditRequestEvent> listEvents(UUID requestId);
}
