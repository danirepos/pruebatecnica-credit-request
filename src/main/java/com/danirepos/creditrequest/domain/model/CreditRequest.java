package com.danirepos.creditrequest.domain.model;

import com.danirepos.creditrequest.domain.exception.InvalidRequestStatusTransitionException;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public class CreditRequest {

    public static final String MXN = "MXN";
    private static final int MONEY_SCALE = 2;
    private static final MathContext DIVISION_CONTEXT = MathContext.DECIMAL64;

    private final UUID id;
    private final UUID customerId;
    private final String customerName;
    private final String customerEmail;
    private final String customerRfc;
    private final BigDecimal requestedAmount;
    private final String currency;
    private final int termMonths;
    private final BigDecimal annualInterestRate;
    private final BigDecimal monthlyPayment;
    private final BigDecimal totalToPay;
    private final BigDecimal amountUsd;
    private final BigDecimal amountEur;
    private final LocalDate exchangeRateDate;
    private RequestStatus status;
    private String statusReason;
    private final OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    private CreditRequest(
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
        this.id = Objects.requireNonNull(id);
        this.customerId = customerId;
        this.customerName = Objects.requireNonNull(customerName);
        this.customerEmail = Objects.requireNonNull(customerEmail);
        this.customerRfc = customerRfc;
        this.requestedAmount = money(Objects.requireNonNull(requestedAmount));
        this.currency = Objects.requireNonNull(currency);
        this.termMonths = termMonths;
        this.annualInterestRate = Objects.requireNonNull(annualInterestRate);
        this.monthlyPayment = money(Objects.requireNonNull(monthlyPayment));
        this.totalToPay = money(Objects.requireNonNull(totalToPay));
        this.amountUsd = amountUsd == null ? null : money(amountUsd);
        this.amountEur = amountEur == null ? null : money(amountEur);
        this.exchangeRateDate = exchangeRateDate;
        this.status = Objects.requireNonNull(status);
        this.statusReason = statusReason;
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }

    public static CreditRequest create(
            UUID id,
            UUID customerId,
            String customerName,
            String customerEmail,
            String customerRfc,
            BigDecimal requestedAmount,
            String currency,
            int termMonths,
            BigDecimal annualInterestRate,
            BigDecimal amountUsd,
            BigDecimal amountEur,
            LocalDate exchangeRateDate,
            OffsetDateTime now
    ) {
        BigDecimal monthlyPayment = calculateMonthlyPayment(requestedAmount, annualInterestRate, termMonths);
        BigDecimal totalToPay = money(monthlyPayment.multiply(BigDecimal.valueOf(termMonths)));
        return new CreditRequest(
                id,
                customerId,
                customerName,
                customerEmail,
                customerRfc,
                requestedAmount,
                currency,
                termMonths,
                annualInterestRate,
                monthlyPayment,
                totalToPay,
                amountUsd,
                amountEur,
                exchangeRateDate,
                RequestStatus.CREATED,
                null,
                now,
                now
        );
    }

    public static CreditRequest restore(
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
        return new CreditRequest(
                id,
                customerId,
                customerName,
                customerEmail,
                customerRfc,
                requestedAmount,
                currency,
                termMonths,
                annualInterestRate,
                monthlyPayment,
                totalToPay,
                amountUsd,
                amountEur,
                exchangeRateDate,
                status,
                statusReason,
                createdAt,
                updatedAt
        );
    }

    public static BigDecimal calculateMonthlyPayment(BigDecimal principal, BigDecimal annualInterestRate, int termMonths) {
        BigDecimal normalizedPrincipal = money(principal);
        if (annualInterestRate.compareTo(BigDecimal.ZERO) == 0) {
            return money(normalizedPrincipal.divide(BigDecimal.valueOf(termMonths), DIVISION_CONTEXT));
        }

        BigDecimal monthlyRate = annualInterestRate.divide(BigDecimal.valueOf(12), DIVISION_CONTEXT);
        double r = monthlyRate.doubleValue();
        double factor = Math.pow(1 + r, -termMonths);
        BigDecimal denominator = BigDecimal.ONE.subtract(BigDecimal.valueOf(factor), DIVISION_CONTEXT);
        BigDecimal payment = normalizedPrincipal.multiply(monthlyRate, DIVISION_CONTEXT)
                .divide(denominator, DIVISION_CONTEXT);
        return money(payment);
    }

    public void changeStatus(RequestStatus nextStatus, String reason, OffsetDateTime now) {
        if (!status.canTransitionTo(nextStatus)) {
            throw new InvalidRequestStatusTransitionException(status, nextStatus);
        }
        this.status = nextStatus;
        this.statusReason = reason;
        this.updatedAt = now;
    }

    public static BigDecimal money(BigDecimal amount) {
        return amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    public UUID id() {
        return id;
    }

    public UUID customerId() {
        return customerId;
    }

    public String customerName() {
        return customerName;
    }

    public String customerEmail() {
        return customerEmail;
    }

    public String customerRfc() {
        return customerRfc;
    }

    public BigDecimal requestedAmount() {
        return requestedAmount;
    }

    public String currency() {
        return currency;
    }

    public int termMonths() {
        return termMonths;
    }

    public BigDecimal annualInterestRate() {
        return annualInterestRate;
    }

    public BigDecimal monthlyPayment() {
        return monthlyPayment;
    }

    public BigDecimal totalToPay() {
        return totalToPay;
    }

    public BigDecimal amountUsd() {
        return amountUsd;
    }

    public BigDecimal amountEur() {
        return amountEur;
    }

    public LocalDate exchangeRateDate() {
        return exchangeRateDate;
    }

    public RequestStatus status() {
        return status;
    }

    public String statusReason() {
        return statusReason;
    }

    public OffsetDateTime createdAt() {
        return createdAt;
    }

    public OffsetDateTime updatedAt() {
        return updatedAt;
    }
}
