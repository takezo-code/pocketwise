package com.portfolio.pocketwise.piggybank.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PiggyBankRequest(

        @NotBlank(message = "is required")
        @Size(max = 60, message = "must have at most 60 characters")
        String name,

        @NotNull(message = "is required")
        @Positive(message = "must be greater than zero")
        @Digits(integer = 17, fraction = 2, message = "must have at most 2 decimal places")
        BigDecimal targetAmount,

        LocalDate targetDate
) {
}
