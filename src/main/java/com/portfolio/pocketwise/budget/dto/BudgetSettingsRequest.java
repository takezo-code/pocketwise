package com.portfolio.pocketwise.budget.dto;

import com.portfolio.pocketwise.budget.BudgetPreset;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record BudgetSettingsRequest(

        @NotNull(message = "is required")
        @PositiveOrZero(message = "cannot be negative")
        @Digits(integer = 17, fraction = 2, message = "must have at most 2 decimal places")
        BigDecimal monthlyIncome,

        @NotNull(message = "is required")
        @Digits(integer = 17, fraction = 2, message = "must have at most 2 decimal places")
        BigDecimal initialBalance,

        @NotNull(message = "is required")
        BudgetPreset preset,

        Integer needsPercent,
        Integer wantsPercent,
        Integer savingsPercent
) {
}
