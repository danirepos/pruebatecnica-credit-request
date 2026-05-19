package com.danirepos.creditrequest.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreditRequestSubmission(
        @NotBlank(message = "customerName is required")
        @Size(min = 3, max = 120, message = "customerName must be between 3 and 120 characters")
        String customerName,

        @NotBlank(message = "customerEmail is required")
        @Email(message = "customerEmail must be a valid email")
        @Size(max = 160, message = "customerEmail must be at most 160 characters")
        String customerEmail,

        @Pattern(regexp = "^[A-Za-z0-9]{12,13}$", message = "customerRfc must contain 12 or 13 alphanumeric characters")
        String customerRfc,

        @NotNull(message = "requestedAmount is required")
        @DecimalMin(value = "0.01", message = "requestedAmount must be greater than 0")
        @DecimalMax(value = "5000000.00", message = "requestedAmount must be at most 5000000.00")
        BigDecimal requestedAmount,

        @Pattern(regexp = "^MXN$", message = "currency must be MXN")
        String currency,

        @NotNull(message = "termMonths is required")
        @Min(value = 6, message = "termMonths must be at least 6")
        @Max(value = 60, message = "termMonths must be at most 60")
        Integer termMonths,

        @NotNull(message = "annualInterestRate is required")
        @DecimalMin(value = "0.05", message = "annualInterestRate must be between 0.05 and 0.60")
        @DecimalMax(value = "0.60", message = "annualInterestRate must be between 0.05 and 0.60")
        BigDecimal annualInterestRate
) {
}
