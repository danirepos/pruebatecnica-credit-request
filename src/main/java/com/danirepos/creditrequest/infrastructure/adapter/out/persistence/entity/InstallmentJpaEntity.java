package com.danirepos.creditrequest.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "installments")
public class InstallmentJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_id", nullable = false)
    private UUID requestId;

    @Column(name = "installment_no", nullable = false)
    private int installmentNo;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "principal", nullable = false, precision = 15, scale = 2)
    private BigDecimal principal;

    @Column(name = "interest", nullable = false, precision = 15, scale = 2)
    private BigDecimal interest;

    @Column(name = "amount_total", nullable = false, precision = 15, scale = 2)
    private BigDecimal amountTotal;

    @Column(name = "paid", nullable = false)
    private boolean paid;

    @Column(name = "paid_at")
    private OffsetDateTime paidAt;

    protected InstallmentJpaEntity() {
    }

    public InstallmentJpaEntity(
            Long id,
            UUID requestId,
            int installmentNo,
            LocalDate dueDate,
            BigDecimal principal,
            BigDecimal interest,
            BigDecimal amountTotal,
            boolean paid,
            OffsetDateTime paidAt
    ) {
        this.id = id;
        this.requestId = requestId;
        this.installmentNo = installmentNo;
        this.dueDate = dueDate;
        this.principal = principal;
        this.interest = interest;
        this.amountTotal = amountTotal;
        this.paid = paid;
        this.paidAt = paidAt;
    }

    public Long getId() {
        return id;
    }

    public UUID getRequestId() {
        return requestId;
    }

    public int getInstallmentNo() {
        return installmentNo;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public BigDecimal getPrincipal() {
        return principal;
    }

    public BigDecimal getInterest() {
        return interest;
    }

    public BigDecimal getAmountTotal() {
        return amountTotal;
    }

    public boolean isPaid() {
        return paid;
    }

    public OffsetDateTime getPaidAt() {
        return paidAt;
    }
}
