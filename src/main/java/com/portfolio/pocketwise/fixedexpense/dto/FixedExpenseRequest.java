package com.portfolio.pocketwise.fixedexpense.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record FixedExpenseRequest(

        @NotBlank(message = "is required")
        @Size(max = 60, message = "must have at most 60 characters")
        String name,

        @NotNull(message = "is required")
        @Positive(message = "must be greater than zero")
        @Digits(integer = 17, fraction = 2, message = "must have at most 2 decimal places")
        BigDecimal expectedAmount,

        @NotNull(message = "is required")
        @Min(value = 1, message = "must be between 1 and 31")
        @Max(value = 31, message = "must be between 1 and 31")
        Integer dueDay,

        @NotNull(message = "is required")
        Long categoryId
) {
}
