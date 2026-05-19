package com.danirepos.creditrequest.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

public record ExchangeRates(
        String baseCurrency,
        LocalDate date,
        Map<String, BigDecimal> rates
) {
    public Optional<BigDecimal> rateFor(String currency) {
        return Optional.ofNullable(rates.get(currency));
    }
}
