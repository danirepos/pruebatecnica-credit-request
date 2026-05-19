package com.danirepos.creditrequest.domain.port.out;

import com.danirepos.creditrequest.domain.model.CreditRequest;
import com.danirepos.creditrequest.domain.model.RequestStatus;

public interface CreditRequestEventPublisher {
    void publishRequestRegistered(CreditRequest creditRequest);

    void publishStatusUpdated(CreditRequest creditRequest, RequestStatus oldStatus);
}
