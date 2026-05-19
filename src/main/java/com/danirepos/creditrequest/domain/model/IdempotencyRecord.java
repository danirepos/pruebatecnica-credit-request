package com.danirepos.creditrequest.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record IdempotencyRecord(
        String key,
        String requestHash,
        UUID requestId,
        OffsetDateTime createdAt
) {
}
