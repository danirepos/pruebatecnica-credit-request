package com.danirepos.creditrequest.infrastructure.adapter.out.external;

import com.danirepos.creditrequest.domain.model.ExchangeRates;
import com.danirepos.creditrequest.domain.port.out.ExchangeRateProvider;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class FrankfurterExchangeRateClient implements ExchangeRateProvider {

    private final RestClient frankfurterRestClient;

    public FrankfurterExchangeRateClient(RestClient frankfurterRestClient) {
        this.frankfurterRestClient = frankfurterRestClient;
    }

    @Override
    @Retry(name = "frankfurter")
    @CircuitBreaker(name = "frankfurter")
    @Cacheable(value = "exchangeRates", key = "#baseCurrency + ':' + #targetCurrencies.toString()")
    public ExchangeRates getRates(String baseCurrency, Set<String> targetCurrencies) {
        String symbols = targetCurrencies.stream()
                .sorted()
                .collect(Collectors.joining(","));

        FrankfurterLatestResponse response = frankfurterRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/latest")
                        .queryParam("base", baseCurrency)
                        .queryParam("symbols", symbols)
                        .build())
                .retrieve()
                .body(FrankfurterLatestResponse.class);

        if (response == null || response.rates() == null || response.rates().isEmpty()) {
            throw new IllegalStateException("Frankfurter returned an empty response");
        }
        return new ExchangeRates(response.base(), response.date(), response.rates());
    }

    record FrankfurterLatestResponse(
            BigDecimal amount,
            String base,
            LocalDate date,
            Map<String, BigDecimal> rates
    ) {
    }
}
