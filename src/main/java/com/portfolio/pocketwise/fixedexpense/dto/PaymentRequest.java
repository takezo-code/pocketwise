package com.portfolio.pocketwise.fixedexpense.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

public record PaymentRequest(

        @NotNull(message = "is required (yyyy-MM)")
        YearMonth month,

        @Positive(message = "must be greater than zero")
        @Digits(integer = 17, fraction = 2, message = "must have at most 2 decimal places")
        BigDecimal amount,

        LocalDate paidOn
) {
}
