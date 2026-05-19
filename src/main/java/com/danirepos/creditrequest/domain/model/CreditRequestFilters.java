package com.danirepos.creditrequest.domain.model;

import java.math.BigDecimal;

public record CreditRequestFilters(
        RequestStatus status,
        String customerRfc,
        BigDecimal minAmount,
        BigDecimal maxAmount
) {
}
