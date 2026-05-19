package com.danirepos.creditrequest.infrastructure.adapter.out.external;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Set;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FrankfurterExchangeRateClientTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance().build();

    @Test
    void getsRatesFromFrankfurterShape() {
        wireMock.stubFor(get(urlPathEqualTo("/latest"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "amount": 1.0,
                                  "base": "MXN",
                                  "date": "2026-05-15",
                                  "rates": {
                                    "EUR": 0.052,
                                    "USD": 0.058
                                  }
                                }
                                """)));
        var adapter = new FrankfurterExchangeRateClient(RestClient.builder()
                .baseUrl(wireMock.baseUrl())
                .build());

        var rates = adapter.getRates("MXN", Set.of("USD", "EUR"));

        assertThat(rates.baseCurrency()).isEqualTo("MXN");
        assertThat(rates.rateFor("USD")).contains(new BigDecimal("0.058"));
    }

    @Test
    void throwsWhenProviderReturnsError() {
        wireMock.stubFor(get(urlPathEqualTo("/latest"))
                .willReturn(aResponse().withStatus(500)));
        var adapter = new FrankfurterExchangeRateClient(RestClient.builder()
                .baseUrl(wireMock.baseUrl())
                .build());

        assertThatThrownBy(() -> adapter.getRates("MXN", Set.of("USD", "EUR")))
                .isInstanceOf(RuntimeException.class);
    }
}
