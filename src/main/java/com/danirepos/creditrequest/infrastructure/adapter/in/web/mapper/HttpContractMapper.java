package com.danirepos.creditrequest.infrastructure.adapter.in.web.mapper;

import com.danirepos.creditrequest.domain.model.CreditRequest;
import com.danirepos.creditrequest.domain.model.CreditRequestEvent;
import com.danirepos.creditrequest.domain.model.Installment;
import com.danirepos.creditrequest.domain.model.PagedResult;
import com.danirepos.creditrequest.domain.port.in.UpdateCreditRequestStatusCommand;
import com.danirepos.creditrequest.domain.port.in.RegisterCreditRequestCommand;
import com.danirepos.creditrequest.infrastructure.adapter.in.web.dto.StatusChangePayload;
import com.danirepos.creditrequest.infrastructure.adapter.in.web.dto.CreditRequestSubmission;
import com.danirepos.creditrequest.infrastructure.adapter.in.web.dto.CreditRequestEventResponse;
import com.danirepos.creditrequest.infrastructure.adapter.in.web.dto.CreditRequestResponse;
import com.danirepos.creditrequest.infrastructure.adapter.in.web.dto.PaymentScheduleItemResponse;
import com.danirepos.creditrequest.infrastructure.adapter.in.web.dto.PageResponse;
import org.springframework.stereotype.Component;

@Component
public class HttpContractMapper {

    public RegisterCreditRequestCommand toCommand(CreditRequestSubmission request) {
        return new RegisterCreditRequestCommand(
                request.customerName(),
                request.customerEmail(),
                request.customerRfc(),
                request.requestedAmount(),
                request.currency(),
                request.termMonths(),
                request.annualInterestRate()
        );
    }

    public UpdateCreditRequestStatusCommand toCommand(StatusChangePayload request) {
        return new UpdateCreditRequestStatusCommand(request.status(), request.reason(), "api");
    }

    public CreditRequestResponse toResponse(CreditRequest creditRequest) {
        return new CreditRequestResponse(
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

    public PageResponse<CreditRequestResponse> toResponse(PagedResult<CreditRequest> page) {
        return new PageResponse<>(
                page.content().stream().map(this::toResponse).toList(),
                page.totalElements(),
                page.totalPages(),
                page.page(),
                page.size()
        );
    }

    public CreditRequestEventResponse toResponse(CreditRequestEvent event) {
        return new CreditRequestEventResponse(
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

    public PaymentScheduleItemResponse toResponse(Installment installment) {
        return new PaymentScheduleItemResponse(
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
}
