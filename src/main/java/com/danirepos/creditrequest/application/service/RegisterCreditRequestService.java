package com.danirepos.creditrequest.application.service;

import com.danirepos.creditrequest.domain.exception.CreditRequestNotFoundException;
import com.danirepos.creditrequest.domain.exception.IdempotencyConflictException;
import com.danirepos.creditrequest.domain.model.CreditRequest;
import com.danirepos.creditrequest.domain.model.CreditRequestEvent;
import com.danirepos.creditrequest.domain.model.RequestStatus;
import com.danirepos.creditrequest.domain.model.Customer;
import com.danirepos.creditrequest.domain.model.ExchangeRates;
import com.danirepos.creditrequest.domain.model.IdempotencyRecord;
import com.danirepos.creditrequest.domain.port.in.RegisterCreditRequestCommand;
import com.danirepos.creditrequest.domain.port.in.RegisterCreditRequestResult;
import com.danirepos.creditrequest.domain.port.in.RegisterCreditRequestUseCase;
import com.danirepos.creditrequest.domain.port.out.CreditRequestEventPublisher;
import com.danirepos.creditrequest.domain.port.out.CreditRequestEventRepository;
import com.danirepos.creditrequest.domain.port.out.CreditRequestRepository;
import com.danirepos.creditrequest.domain.port.out.CustomerRepository;
import com.danirepos.creditrequest.domain.port.out.ExchangeRateProvider;
import com.danirepos.creditrequest.domain.port.out.IdempotencyRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Set;
import java.util.UUID;

@Service
public class RegisterCreditRequestService implements RegisterCreditRequestUseCase {

    private static final Logger log = LoggerFactory.getLogger(RegisterCreditRequestService.class);
    private static final Set<String> TARGET_CURRENCIES = Set.of("USD", "EUR");

    private final CreditRequestRepository creditRequestRepository;
    private final CustomerRepository customerRepository;
    private final ExchangeRateProvider exchangeRateProvider;
    private final CreditRequestEventRepository eventRepository;
    private final IdempotencyRecordRepository idempotencyRecordRepository;
    private final CreditRequestEventPublisher eventPublisher;
    private final Clock clock;

    public RegisterCreditRequestService(
            CreditRequestRepository creditRequestRepository,
            CustomerRepository customerRepository,
            ExchangeRateProvider exchangeRateProvider,
            CreditRequestEventRepository eventRepository,
            IdempotencyRecordRepository idempotencyRecordRepository,
            CreditRequestEventPublisher eventPublisher,
            Clock clock
    ) {
        this.creditRequestRepository = creditRequestRepository;
        this.customerRepository = customerRepository;
        this.exchangeRateProvider = exchangeRateProvider;
        this.eventRepository = eventRepository;
        this.idempotencyRecordRepository = idempotencyRecordRepository;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public RegisterCreditRequestResult register(RegisterCreditRequestCommand command, String idempotencyKey) {
        RegisterCreditRequestCommand normalizedCommand = normalize(command);
        String normalizedKey = normalizeKey(idempotencyKey);
        String requestHash = hash(normalizedCommand);

        if (normalizedKey != null) {
            var existingRecord = idempotencyRecordRepository.findByKey(normalizedKey);
            if (existingRecord.isPresent()) {
                IdempotencyRecord record = existingRecord.get();
                if (!record.requestHash().equals(requestHash)) {
                    throw new IdempotencyConflictException(normalizedKey);
                }
                CreditRequest existing = creditRequestRepository.findById(record.requestId())
                        .orElseThrow(() -> new CreditRequestNotFoundException(record.requestId()));
                return new RegisterCreditRequestResult(existing, true);
            }
        }

        OffsetDateTime now = OffsetDateTime.now(clock);
        Customer customer = resolveCustomer(normalizedCommand, now);
        ExchangeAmounts exchangeAmounts = fetchExchangeAmounts(normalizedCommand.requestedAmount());

        CreditRequest creditRequest = CreditRequest.create(
                UUID.randomUUID(),
                customer.id(),
                normalizedCommand.customerName(),
                normalizedCommand.customerEmail(),
                normalizedCommand.customerRfc(),
                normalizedCommand.requestedAmount(),
                normalizedCommand.currency(),
                normalizedCommand.termMonths(),
                normalizedCommand.annualInterestRate(),
                exchangeAmounts.amountUsd(),
                exchangeAmounts.amountEur(),
                exchangeAmounts.exchangeRateDate(),
                now
        );

        CreditRequest saved = creditRequestRepository.save(creditRequest);
        eventRepository.save(new CreditRequestEvent(
                null,
                saved.id(),
                "REQUEST_REGISTERED",
                null,
                RequestStatus.CREATED,
                "{\"requestId\":\"" + saved.id() + "\"}",
                now,
                "system"
        ));

        if (normalizedKey != null) {
            idempotencyRecordRepository.save(new IdempotencyRecord(normalizedKey, requestHash, saved.id(), now));
        }

        eventPublisher.publishRequestRegistered(saved);
        return new RegisterCreditRequestResult(saved, false);
    }

    private Customer resolveCustomer(RegisterCreditRequestCommand command, OffsetDateTime now) {
        if (command.customerRfc() != null) {
            return customerRepository.findByRfc(command.customerRfc())
                    .orElseGet(() -> customerRepository.save(new Customer(
                            UUID.randomUUID(),
                            command.customerRfc(),
                            command.customerName(),
                            command.customerEmail(),
                            null,
                            now
                    )));
        }
        return customerRepository.save(new Customer(
                UUID.randomUUID(),
                null,
                command.customerName(),
                command.customerEmail(),
                null,
                now
        ));
    }

    private ExchangeAmounts fetchExchangeAmounts(BigDecimal requestedAmount) {
        try {
            ExchangeRates exchangeRates = exchangeRateProvider.getRates(CreditRequest.MXN, TARGET_CURRENCIES);
            BigDecimal amountUsd = exchangeRates.rateFor("USD")
                    .map(rate -> CreditRequest.money(requestedAmount.multiply(rate)))
                    .orElse(null);
            BigDecimal amountEur = exchangeRates.rateFor("EUR")
                    .map(rate -> CreditRequest.money(requestedAmount.multiply(rate)))
                    .orElse(null);
            return new ExchangeAmounts(amountUsd, amountEur, exchangeRates.date());
        } catch (RuntimeException ex) {
            log.warn("Could not enrich credit request with exchange rates. Credit request will be stored without FX amounts.", ex);
            return ExchangeAmounts.empty();
        }
    }

    private RegisterCreditRequestCommand normalize(RegisterCreditRequestCommand command) {
        String currency = command.currency() == null || command.currency().isBlank()
                ? CreditRequest.MXN
                : command.currency().trim().toUpperCase();
        String rfc = command.customerRfc() == null || command.customerRfc().isBlank()
                ? null
                : command.customerRfc().trim().toUpperCase();
        return new RegisterCreditRequestCommand(
                command.customerName().trim(),
                command.customerEmail().trim().toLowerCase(),
                rfc,
                command.requestedAmount(),
                currency,
                command.termMonths(),
                command.annualInterestRate()
        );
    }

    private String normalizeKey(String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return null;
        }
        return idempotencyKey.trim();
    }

    private String hash(RegisterCreditRequestCommand command) {
        String canonical = String.join("|",
                command.customerName(),
                command.customerEmail(),
                String.valueOf(command.customerRfc()),
                command.requestedAmount().stripTrailingZeros().toPlainString(),
                command.currency(),
                String.valueOf(command.termMonths()),
                command.annualInterestRate().stripTrailingZeros().toPlainString()
        );
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(canonical.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }

    private record ExchangeAmounts(BigDecimal amountUsd, BigDecimal amountEur, java.time.LocalDate exchangeRateDate) {
        static ExchangeAmounts empty() {
            return new ExchangeAmounts(null, null, null);
        }
    }
}
