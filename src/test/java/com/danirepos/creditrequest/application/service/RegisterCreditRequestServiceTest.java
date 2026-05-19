package com.danirepos.creditrequest.application.service;

import com.danirepos.creditrequest.domain.exception.IdempotencyConflictException;
import com.danirepos.creditrequest.domain.model.CreditRequest;
import com.danirepos.creditrequest.domain.model.CreditRequestEvent;
import com.danirepos.creditrequest.domain.model.Customer;
import com.danirepos.creditrequest.domain.model.ExchangeRates;
import com.danirepos.creditrequest.domain.model.IdempotencyRecord;
import com.danirepos.creditrequest.domain.port.in.RegisterCreditRequestCommand;
import com.danirepos.creditrequest.domain.port.out.CreditRequestEventPublisher;
import com.danirepos.creditrequest.domain.port.out.CreditRequestEventRepository;
import com.danirepos.creditrequest.domain.port.out.CreditRequestRepository;
import com.danirepos.creditrequest.domain.port.out.CustomerRepository;
import com.danirepos.creditrequest.domain.port.out.ExchangeRateProvider;
import com.danirepos.creditrequest.domain.port.out.IdempotencyRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegisterCreditRequestServiceTest {

    private CreditRequestRepository creditRequestRepository;
    private CustomerRepository customerRepository;
    private ExchangeRateProvider exchangeRateProvider;
    private CreditRequestEventRepository eventRepository;
    private IdempotencyRecordRepository idempotencyRepository;
    private CreditRequestEventPublisher eventPublisher;
    private RegisterCreditRequestService service;

    @BeforeEach
    void setUp() {
        creditRequestRepository = mock(CreditRequestRepository.class);
        customerRepository = mock(CustomerRepository.class);
        exchangeRateProvider = mock(ExchangeRateProvider.class);
        eventRepository = mock(CreditRequestEventRepository.class);
        idempotencyRepository = mock(IdempotencyRecordRepository.class);
        eventPublisher = mock(CreditRequestEventPublisher.class);

        when(creditRequestRepository.save(any(CreditRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(customerRepository.findByRfc("PERJ850101ABC")).thenReturn(Optional.empty());
        when(eventRepository.save(any(CreditRequestEvent.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service = new RegisterCreditRequestService(
                creditRequestRepository,
                customerRepository,
                exchangeRateProvider,
                eventRepository,
                idempotencyRepository,
                eventPublisher,
                Clock.fixed(Instant.parse("2026-05-16T12:00:00Z"), ZoneOffset.UTC)
        );
    }

    @Test
    void registersRequestWithUsdAndEurAmountsWhenExchangeProviderSucceeds() {
        when(idempotencyRepository.findByKey("request-1")).thenReturn(Optional.empty());
        when(exchangeRateProvider.getRates("MXN", java.util.Set.of("USD", "EUR"))).thenReturn(new ExchangeRates(
                "MXN",
                LocalDate.parse("2026-05-15"),
                Map.of("USD", new BigDecimal("0.058"), "EUR", new BigDecimal("0.052"))
        ));

        var result = service.register(command(), "request-1");

        assertThat(result.idempotentReplay()).isFalse();
        assertThat(result.creditRequest().status().name()).isEqualTo("CREATED");
        assertThat(result.creditRequest().amountUsd()).isEqualByComparingTo("14500.00");
        assertThat(result.creditRequest().amountEur()).isEqualByComparingTo("13000.00");
        assertThat(result.creditRequest().exchangeRateDate()).isEqualTo(LocalDate.parse("2026-05-15"));
        verify(eventPublisher).publishRequestRegistered(result.creditRequest());
    }

    @Test
    void registersRequestWithoutFxAmountsWhenExchangeProviderFails() {
        when(exchangeRateProvider.getRates("MXN", java.util.Set.of("USD", "EUR")))
                .thenThrow(new RuntimeException("timeout"));

        var result = service.register(command(), null);

        assertThat(result.creditRequest().amountUsd()).isNull();
        assertThat(result.creditRequest().amountEur()).isNull();
        assertThat(result.creditRequest().exchangeRateDate()).isNull();
    }

    @Test
    void rejectsSameIdempotencyKeyWithDifferentPayload() {
        when(idempotencyRepository.findByKey("request-1")).thenReturn(Optional.of(new IdempotencyRecord(
                "request-1",
                "different-hash",
                UUID.randomUUID(),
                java.time.OffsetDateTime.now()
        )));

        assertThatThrownBy(() -> service.register(command(), "request-1"))
                .isInstanceOf(IdempotencyConflictException.class);
    }

    private RegisterCreditRequestCommand command() {
        return new RegisterCreditRequestCommand(
                "Juan Perez Ramirez",
                "juan.perez@example.com",
                "PERJ850101ABC",
                new BigDecimal("250000.00"),
                "MXN",
                24,
                new BigDecimal("0.18")
        );
    }
}
