package com.danirepos.creditrequest.application.service;

import com.danirepos.creditrequest.domain.exception.CreditRequestNotFoundException;
import com.danirepos.creditrequest.domain.model.CreditRequestEvent;
import com.danirepos.creditrequest.domain.port.in.ListCreditRequestEventsUseCase;
import com.danirepos.creditrequest.domain.port.out.CreditRequestEventRepository;
import com.danirepos.creditrequest.domain.port.out.CreditRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListCreditRequestEventsService implements ListCreditRequestEventsUseCase {

    private final CreditRequestRepository creditRequestRepository;
    private final CreditRequestEventRepository eventRepository;

    public ListCreditRequestEventsService(
            CreditRequestRepository creditRequestRepository,
            CreditRequestEventRepository eventRepository
    ) {
        this.creditRequestRepository = creditRequestRepository;
        this.eventRepository = eventRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CreditRequestEvent> listEvents(UUID requestId) {
        creditRequestRepository.findById(requestId)
                .orElseThrow(() -> new CreditRequestNotFoundException(requestId));
        return eventRepository.findByRequestId(requestId);
    }
}
