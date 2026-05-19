package com.danirepos.creditrequest.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record Installment(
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
