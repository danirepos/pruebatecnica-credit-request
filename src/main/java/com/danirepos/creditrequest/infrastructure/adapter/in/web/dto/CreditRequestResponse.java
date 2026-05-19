package com.danirepos.creditrequest.infrastructure.adapter.in.web.dto;

import com.danirepos.creditrequest.domain.model.RequestStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CreditRequestResponse(
        UUID id,
        UUID customerId,
        String customerName,
        String customerEmail,
        String customerRfc,
        BigDecimal requestedAmount,
        String currency,
        int termMonths,
        BigDecimal annualInterestRate,
        BigDecimal monthlyPayment,
        BigDecimal totalToPay,
        BigDecimal amountUsd,
        BigDecimal amountEur,
        LocalDate exchangeRateDate,
        RequestStatus status,
        String statusReason,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
