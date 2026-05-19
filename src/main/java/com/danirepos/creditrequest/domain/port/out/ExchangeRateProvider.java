package com.danirepos.creditrequest.domain.port.out;

import com.danirepos.creditrequest.domain.model.ExchangeRates;

import java.util.Set;

public interface ExchangeRateProvider {
    ExchangeRates getRates(String baseCurrency, Set<String> targetCurrencies);
}
