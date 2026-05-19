package com.danirepos.creditrequest.domain.model;

import com.danirepos.creditrequest.domain.exception.InvalidRequestStatusTransitionException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CreditRequestTest {

    @Test
    void calculatesMonthlyPaymentWithFrenchAmortization() {
        BigDecimal payment = CreditRequest.calculateMonthlyPayment(
                new BigDecimal("250000.00"),
                new BigDecimal("0.18"),
                24
        );

        assertThat(payment).isEqualByComparingTo("12481.03");
    }

    @Test
    void calculatesMonthlyPaymentWithZeroRate() {
        BigDecimal payment = CreditRequest.calculateMonthlyPayment(
                new BigDecimal("120000.00"),
                BigDecimal.ZERO,
                12
        );

        assertThat(payment).isEqualByComparingTo("10000.00");
    }

    @Test
    void changesStatusWhenTransitionIsAllowed() {
        CreditRequest creditRequest = sampleRequest(RequestStatus.CREATED);

        creditRequest.changeStatus(RequestStatus.UNDER_REVIEW, "Analyst review", OffsetDateTime.parse("2026-05-16T12:30:00Z"));

        assertThat(creditRequest.status()).isEqualTo(RequestStatus.UNDER_REVIEW);
        assertThat(creditRequest.statusReason()).isEqualTo("Analyst review");
    }

    @Test
    void rejectsInvalidStatusTransition() {
        CreditRequest creditRequest = sampleRequest(RequestStatus.CREATED);

        assertThatThrownBy(() -> creditRequest.changeStatus(RequestStatus.APPROVED, "Too soon", OffsetDateTime.now()))
                .isInstanceOf(InvalidRequestStatusTransitionException.class)
                .hasMessageContaining("CREATED to APPROVED");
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
