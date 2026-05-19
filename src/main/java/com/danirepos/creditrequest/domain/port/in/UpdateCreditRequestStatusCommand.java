package com.danirepos.creditrequest.domain.port.in;

import com.danirepos.creditrequest.domain.model.RequestStatus;

public record UpdateCreditRequestStatusCommand(
        RequestStatus status,
        String reason,
        String actor
) {
}
