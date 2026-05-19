package com.danirepos.creditrequest.infrastructure.adapter.in.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PaymentScheduleItemResponse(
        Long id,
        UUID requestId,
        int installmentNo,
        LocalDate dueDate,
        BigDecimal principal,
        BigDecimal interest,
        BigDecimal amountTotal,
        boolean paid,
        OffsetDateTime paidAt
) {
}
