package com.danirepos.creditrequest.infrastructure.adapter.out.persistence.entity;

import com.danirepos.creditrequest.domain.model.RequestStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "credit_requests")
public class CreditRequestJpaEntity {

    @Id
    private UUID id;

    @Column(name = "customer_id")
    private UUID customerId;

    @Column(name = "customer_name", nullable = false, length = 120)
    private String customerName;

    @Column(name = "customer_email", nullable = false, length = 160)
    private String customerEmail;

    @Column(name = "customer_rfc", length = 13)
    private String customerRfc;

    @Column(name = "requested_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal requestedAmount;

    @Column(name = "currency", nullable = false, length = 3, columnDefinition = "char(3)")
    private String currency;

    @Column(name = "term_months", nullable = false)
    private int termMonths;

    @Column(name = "annual_interest_rate", nullable = false, precision = 5, scale = 4)
    private BigDecimal annualInterestRate;

    @Column(name = "monthly_payment", nullable = false, precision = 15, scale = 2)
    private BigDecimal monthlyPayment;

    @Column(name = "total_to_pay", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalToPay;

    @Column(name = "amount_usd", precision = 15, scale = 2)
    private BigDecimal amountUsd;

    @Column(name = "amount_eur", precision = 15, scale = 2)
    private BigDecimal amountEur;

    @Column(name = "exchange_rate_date")
    private LocalDate exchangeRateDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RequestStatus status;

    @Column(name = "status_reason")
    private String statusReason;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected CreditRequestJpaEntity() {
    }

    public CreditRequestJpaEntity(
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
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.customerRfc = customerRfc;
        this.requestedAmount = requestedAmount;
        this.currency = currency;
        this.termMonths = termMonths;
        this.annualInterestRate = annualInterestRate;
        this.monthlyPayment = monthlyPayment;
        this.totalToPay = totalToPay;
        this.amountUsd = amountUsd;
        this.amountEur = amountEur;
        this.exchangeRateDate = exchangeRateDate;
        this.status = status;
        this.statusReason = statusReason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public String getCustomerRfc() {
        return customerRfc;
    }

    public BigDecimal getRequestedAmount() {
        return requestedAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public int getTermMonths() {
        return termMonths;
    }

    public BigDecimal getAnnualInterestRate() {
        return annualInterestRate;
    }

    public BigDecimal getMonthlyPayment() {
        return monthlyPayment;
    }

    public BigDecimal getTotalToPay() {
        return totalToPay;
    }

    public BigDecimal getAmountUsd() {
        return amountUsd;
    }

    public BigDecimal getAmountEur() {
        return amountEur;
    }

    public LocalDate getExchangeRateDate() {
        return exchangeRateDate;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public String getStatusReason() {
        return statusReason;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}
