package com.danirepos.creditrequest.application.service;

import com.danirepos.creditrequest.domain.exception.InvalidRequestStatusTransitionException;
import com.danirepos.creditrequest.domain.model.CreditRequest;
import com.danirepos.creditrequest.domain.model.CreditRequestEvent;
import com.danirepos.creditrequest.domain.model.RequestStatus;
import com.danirepos.creditrequest.domain.model.Installment;
import com.danirepos.creditrequest.domain.port.in.UpdateCreditRequestStatusCommand;
import com.danirepos.creditrequest.domain.port.out.CreditRequestEventPublisher;
import com.danirepos.creditrequest.domain.port.out.CreditRequestEventRepository;
import com.danirepos.creditrequest.domain.port.out.CreditRequestRepository;
import com.danirepos.creditrequest.domain.port.out.InstallmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UpdateCreditRequestStatusServiceTest {

    private CreditRequestRepository creditRequestRepository;
    private CreditRequestEventRepository eventRepository;
    private InstallmentRepository installmentRepository;
    private CreditRequestEventPublisher eventPublisher;
    private UpdateCreditRequestStatusService service;

    @BeforeEach
    void setUp() {
        creditRequestRepository = mock(CreditRequestRepository.class);
        eventRepository = mock(CreditRequestEventRepository.class);
        installmentRepository = mock(InstallmentRepository.class);
        eventPublisher = mock(CreditRequestEventPublisher.class);

        when(creditRequestRepository.save(any(CreditRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(eventRepository.save(any(CreditRequestEvent.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service = new UpdateCreditRequestStatusService(
                creditRequestRepository,
                eventRepository,
                installmentRepository,
                eventPublisher,
                Clock.fixed(Instant.parse("2026-05-16T12:00:00Z"), ZoneOffset.UTC)
        );
    }

    @Test
    void changesCreatedRequestToUnderReview() {
        CreditRequest creditRequest = sampleRequest(RequestStatus.CREATED);
        when(creditRequestRepository.findById(creditRequest.id())).thenReturn(Optional.of(creditRequest));

        CreditRequest result = service.changeStatus(creditRequest.id(), new UpdateCreditRequestStatusCommand(
                RequestStatus.UNDER_REVIEW,
                "Ready for review",
                "api"
        ));

        assertThat(result.status()).isEqualTo(RequestStatus.UNDER_REVIEW);
        verify(eventPublisher).publishStatusUpdated(result, RequestStatus.CREATED);
    }

    @Test
    void rejectsCreatedToApprovedTransition() {
        CreditRequest creditRequest = sampleRequest(RequestStatus.CREATED);
        when(creditRequestRepository.findById(creditRequest.id())).thenReturn(Optional.of(creditRequest));

        assertThatThrownBy(() -> service.changeStatus(creditRequest.id(), new UpdateCreditRequestStatusCommand(
                RequestStatus.APPROVED,
                "Too soon",
                "api"
        ))).isInstanceOf(InvalidRequestStatusTransitionException.class);
    }

    @Test
    void generatesInstallmentsWhenRequestIsApproved() {
        CreditRequest creditRequest = sampleRequest(RequestStatus.UNDER_REVIEW);
        when(creditRequestRepository.findById(creditRequest.id())).thenReturn(Optional.of(creditRequest));
        when(installmentRepository.existsByRequestId(creditRequest.id())).thenReturn(false);
        when(installmentRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        service.changeStatus(creditRequest.id(), new UpdateCreditRequestStatusCommand(
                RequestStatus.APPROVED,
                "Policy approved",
                "api"
        ));

        ArgumentCaptor<List<Installment>> captor = ArgumentCaptor.forClass(List.class);
        verify(installmentRepository).saveAll(captor.capture());
        assertThat(captor.getValue()).hasSize(24);
        assertThat(captor.getValue().get(0).installmentNo()).isEqualTo(1);
    }

    private CreditRequest sampleRequest(RequestStatus status) {
        OffsetDateTime now = OffsetDateTime.parse("2026-05-16T12:00:00Z");
        return CreditRequest.restore(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Juan Perez Ramirez",
                "juan.perez@example.com",
                "PERJ850101ABC",
                new BigDecimal("250000.00"),
                "MXN",
                24,
                new BigDecimal("0.18"),
                new BigDecimal("12481.06"),
                new BigDecimal("299545.44"),
                new BigDecimal("14500.00"),
                new BigDecimal("13000.00"),
                java.time.LocalDate.parse("2026-05-15"),
                status,
                null,
                now,
                now
        );
    }
}
