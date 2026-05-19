package com.danirepos.creditrequest.application.service;

import com.danirepos.creditrequest.domain.exception.CreditRequestNotFoundException;
import com.danirepos.creditrequest.domain.model.CreditRequest;
import com.danirepos.creditrequest.domain.model.CreditRequestEvent;
import com.danirepos.creditrequest.domain.model.RequestStatus;
import com.danirepos.creditrequest.domain.model.Installment;
import com.danirepos.creditrequest.domain.port.in.UpdateCreditRequestStatusCommand;
import com.danirepos.creditrequest.domain.port.in.UpdateCreditRequestStatusUseCase;
import com.danirepos.creditrequest.domain.port.out.CreditRequestEventPublisher;
import com.danirepos.creditrequest.domain.port.out.CreditRequestEventRepository;
import com.danirepos.creditrequest.domain.port.out.CreditRequestRepository;
import com.danirepos.creditrequest.domain.port.out.InstallmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class UpdateCreditRequestStatusService implements UpdateCreditRequestStatusUseCase {

    private final CreditRequestRepository creditRequestRepository;
    private final CreditRequestEventRepository eventRepository;
    private final InstallmentRepository installmentRepository;
    private final CreditRequestEventPublisher eventPublisher;
    private final Clock clock;

    public UpdateCreditRequestStatusService(
            CreditRequestRepository creditRequestRepository,
            CreditRequestEventRepository eventRepository,
            InstallmentRepository installmentRepository,
            CreditRequestEventPublisher eventPublisher,
            Clock clock
    ) {
        this.creditRequestRepository = creditRequestRepository;
        this.eventRepository = eventRepository;
        this.installmentRepository = installmentRepository;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public CreditRequest changeStatus(UUID id, UpdateCreditRequestStatusCommand command) {
        CreditRequest creditRequest = creditRequestRepository.findById(id)
                .orElseThrow(() -> new CreditRequestNotFoundException(id));
        RequestStatus oldStatus = creditRequest.status();
        OffsetDateTime now = OffsetDateTime.now(clock);

        creditRequest.changeStatus(command.status(), command.reason(), now);
        CreditRequest saved = creditRequestRepository.save(creditRequest);

        eventRepository.save(new CreditRequestEvent(
                null,
                saved.id(),
                "STATUS_CHANGED",
                oldStatus,
                saved.status(),
                "{\"reason\":\"" + escapeJson(command.reason()) + "\"}",
                now,
                command.actor() == null || command.actor().isBlank() ? "system" : command.actor()
        ));

        if (saved.status() == RequestStatus.APPROVED && !installmentRepository.existsByRequestId(saved.id())) {
            installmentRepository.saveAll(generateInstallments(saved, LocalDate.now(clock)));
        }

        eventPublisher.publishStatusUpdated(saved, oldStatus);
        return saved;
    }

    private List<Installment> generateInstallments(CreditRequest creditRequest, LocalDate baseDate) {
        List<Installment> installments = new ArrayList<>();
        BigDecimal remaining = creditRequest.requestedAmount();
        BigDecimal monthlyRate = creditRequest.annualInterestRate().divide(BigDecimal.valueOf(12), MathContext.DECIMAL64);

        for (int installmentNo = 1; installmentNo <= creditRequest.termMonths(); installmentNo++) {
            boolean lastInstallment = installmentNo == creditRequest.termMonths();
            BigDecimal interest = CreditRequest.money(remaining.multiply(monthlyRate));
            BigDecimal principal;
            BigDecimal amountTotal;

            if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
                principal = lastInstallment
                        ? remaining
                        : CreditRequest.money(creditRequest.requestedAmount()
                        .divide(BigDecimal.valueOf(creditRequest.termMonths()), MathContext.DECIMAL64));
                interest = BigDecimal.ZERO.setScale(2);
                amountTotal = principal;
            } else if (lastInstallment) {
                principal = remaining;
                amountTotal = CreditRequest.money(principal.add(interest));
            } else {
                principal = CreditRequest.money(creditRequest.monthlyPayment().subtract(interest));
                if (principal.compareTo(remaining) > 0) {
                    principal = remaining;
                }
                amountTotal = CreditRequest.money(principal.add(interest));
            }

            installments.add(new Installment(
                    null,
                    creditRequest.id(),
                    installmentNo,
                    baseDate.plusMonths(installmentNo),
                    principal,
                    interest,
                    amountTotal,
                    false,
                    null
            ));
            remaining = CreditRequest.money(remaining.subtract(principal));
        }
        return installments;
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
