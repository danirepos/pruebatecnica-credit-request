package com.danirepos.creditrequest.infrastructure.adapter.in.web.dto;

import com.danirepos.creditrequest.domain.model.RequestStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StatusChangePayload(
        @NotNull(message = "status is required")
        RequestStatus status,

        @Size(max = 500, message = "reason must be at most 500 characters")
        String reason
) {
}
