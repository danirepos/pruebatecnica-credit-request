package com.danirepos.creditrequest.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CreditRequestEvent(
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
