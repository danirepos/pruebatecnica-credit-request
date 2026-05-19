package com.danirepos.creditrequest.domain.port.in;

import java.math.BigDecimal;

public record RegisterCreditRequestCommand(
        String customerName,
        String customerEmail,
        String customerRfc,
        BigDecimal requestedAmount,
        String currency,
        int termMonths,
        BigDecimal annualInterestRate
) {
}
