package com.portfolio.pocketwise.category.dto;

import com.portfolio.pocketwise.category.BudgetGroup;
import com.portfolio.pocketwise.category.CategoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoryRequest(

        @NotBlank(message = "Campo obrigatório")
        @Size(max = 60, message = "Use no máximo 60 caracteres")
        String name,

        @NotNull(message = "Campo obrigatório (INCOME ou EXPENSE)")
        CategoryType type,

        BudgetGroup budgetGroup
) {
}
