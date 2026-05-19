package com.danirepos.creditrequest.infrastructure.adapter.in.web;

import com.danirepos.creditrequest.infrastructure.adapter.in.web.dto.CreditRequestSubmission;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class CreditRequestSubmissionValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsValidRequest() {
        var request = new CreditRequestSubmission(
                "Juan Perez Ramirez",
                "juan.perez@example.com",
                "PERJ850101ABC",
                new BigDecimal("250000.00"),
                "MXN",
                24,
                new BigDecimal("0.18")
        );

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void rejectsInvalidRfcAmountTermAndRate() {
        var request = new CreditRequestSubmission(
                "JP",
                "bad-email",
                "BAD",
                new BigDecimal("0"),
                "USD",
                5,
                new BigDecimal("0.90")
        );

        assertThat(validator.validate(request)).hasSizeGreaterThanOrEqualTo(6);
    }
}
