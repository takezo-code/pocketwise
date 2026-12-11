package com.portfolio.pocketwise.budget.dto;

import com.portfolio.pocketwise.budget.BudgetPreset;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record BudgetSettingsRequest(

        @NotNull(message = "Campo obrigatório")
        @PositiveOrZero(message = "Não pode ser negativo")
        @Digits(integer = 17, fraction = 2, message = "Use no máximo 2 casas decimais")
        BigDecimal monthlyIncome,

        @NotNull(message = "Campo obrigatório")
        @Digits(integer = 17, fraction = 2, message = "Use no máximo 2 casas decimais")
        BigDecimal initialBalance,

        @NotNull(message = "Campo obrigatório")
        BudgetPreset preset,

        Integer needsPercent,
        Integer wantsPercent,
        Integer savingsPercent
) {
}
