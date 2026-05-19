package com.danirepos.creditrequest.infrastructure.adapter.in.web.dto;

import com.danirepos.creditrequest.domain.model.RequestStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CreditRequestEventResponse(
        Long id,
        UUID requestId,
        String eventType,
        RequestStatus oldStatus,
        RequestStatus newStatus,
        String payload,
        OffsetDateTime occurredAt,
        String actor
) {
}
