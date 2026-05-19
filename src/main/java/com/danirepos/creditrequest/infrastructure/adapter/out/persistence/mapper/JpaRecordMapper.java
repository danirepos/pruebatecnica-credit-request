package com.danirepos.creditrequest.infrastructure.adapter.out.persistence.mapper;

import com.danirepos.creditrequest.domain.model.CreditRequest;
import com.danirepos.creditrequest.domain.model.CreditRequestEvent;
import com.danirepos.creditrequest.domain.model.Customer;
import com.danirepos.creditrequest.domain.model.IdempotencyRecord;
import com.danirepos.creditrequest.domain.model.Installment;
import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.entity.CreditRequestEventJpaEntity;
import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.entity.CreditRequestJpaEntity;
import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.entity.CustomerJpaEntity;
import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.entity.IdempotencyRecordJpaEntity;
import com.danirepos.creditrequest.infrastructure.adapter.out.persistence.entity.InstallmentJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class JpaRecordMapper {

    public CreditRequest toDomain(CreditRequestJpaEntity entity) {
        return CreditRequest.restore(
                entity.getId(),
                entity.getCustomerId(),
                entity.getCustomerName(),
                entity.getCustomerEmail(),
                entity.getCustomerRfc(),
                entity.getRequestedAmount(),
                entity.getCurrency(),
                entity.getTermMonths(),
                entity.getAnnualInterestRate(),
                entity.getMonthlyPayment(),
                entity.getTotalToPay(),
                entity.getAmountUsd(),
                entity.getAmountEur(),
                entity.getExchangeRateDate(),
                entity.getStatus(),
                entity.getStatusReason(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public CreditRequestJpaEntity toEntity(CreditRequest creditRequest) {
        return new CreditRequestJpaEntity(
                creditRequest.id(),
                creditRequest.customerId(),
                creditRequest.customerName(),
                creditRequest.customerEmail(),
                creditRequest.customerRfc(),
                creditRequest.requestedAmount(),
                creditRequest.currency(),
                creditRequest.termMonths(),
                creditRequest.annualInterestRate(),
                creditRequest.monthlyPayment(),
                creditRequest.totalToPay(),
                creditRequest.amountUsd(),
                creditRequest.amountEur(),
                creditRequest.exchangeRateDate(),
                creditRequest.status(),
                creditRequest.statusReason(),
                creditRequest.createdAt(),
                creditRequest.updatedAt()
        );
    }

    public Customer toDomain(CustomerJpaEntity entity) {
        return new Customer(
                entity.getId(),
                entity.getRfc(),
                entity.getFullName(),
                entity.getEmail(),
                entity.getPhone(),
                entity.getCreatedAt()
        );
    }

    public CustomerJpaEntity toEntity(Customer customer) {
        return new CustomerJpaEntity(
                customer.id(),
                customer.rfc(),
                customer.fullName(),
                customer.email(),
                customer.phone(),
                customer.createdAt()
        );
    }

    public CreditRequestEvent toDomain(CreditRequestEventJpaEntity entity) {
        return new CreditRequestEvent(
                entity.getId(),
                entity.getRequestId(),
                entity.getEventType(),
                entity.getOldStatus(),
                entity.getNewStatus(),
                entity.getPayload(),
                entity.getOccurredAt(),
                entity.getActor()
        );
    }

    public CreditRequestEventJpaEntity toEntity(CreditRequestEvent event) {
        return new CreditRequestEventJpaEntity(
                event.id(),
                event.requestId(),
                event.eventType(),
                event.oldStatus(),
                event.newStatus(),
                event.payload(),
                event.occurredAt(),
                event.actor()
        );
    }

    public Installment toDomain(InstallmentJpaEntity entity) {
        return new Installment(
                entity.getId(),
                entity.getRequestId(),
                entity.getInstallmentNo(),
                entity.getDueDate(),
                entity.getPrincipal(),
                entity.getInterest(),
                entity.getAmountTotal(),
                entity.isPaid(),
                entity.getPaidAt()
        );
    }

    public InstallmentJpaEntity toEntity(Installment installment) {
        return new InstallmentJpaEntity(
                installment.id(),
                installment.requestId(),
                installment.installmentNo(),
                installment.dueDate(),
                installment.principal(),
                installment.interest(),
                installment.amountTotal(),
                installment.paid(),
                installment.paidAt()
        );
    }

    public IdempotencyRecord toDomain(IdempotencyRecordJpaEntity entity) {
        return new IdempotencyRecord(
                entity.getIdempotencyKey(),
                entity.getRequestHash(),
                entity.getRequestId(),
                entity.getCreatedAt()
        );
    }

    public IdempotencyRecordJpaEntity toEntity(IdempotencyRecord record) {
        return new IdempotencyRecordJpaEntity(
                record.key(),
                record.requestHash(),
                record.requestId(),
                record.createdAt()
        );
    }
}
