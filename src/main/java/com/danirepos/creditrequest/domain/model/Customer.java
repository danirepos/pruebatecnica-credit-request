package com.danirepos.creditrequest.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Customer(
        UUID id,
        String rfc,
        String fullName,
        String email,
        String phone,
        OffsetDateTime createdAt
) {
}
