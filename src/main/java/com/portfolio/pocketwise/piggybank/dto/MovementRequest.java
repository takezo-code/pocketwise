package com.portfolio.pocketwise.piggybank.dto;

import com.portfolio.pocketwise.piggybank.MovementType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MovementRequest(

        @NotNull(message = "is required (DEPOSIT or WITHDRAWAL)")
        MovementType type,

        @NotNull(message = "is required")
        @Positive(message = "must be greater than zero")
        @Digits(integer = 17, fraction = 2, message = "must have at most 2 decimal places")
        BigDecimal amount,

        LocalDate date
) {
}
