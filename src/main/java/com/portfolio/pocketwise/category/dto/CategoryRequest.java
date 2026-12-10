package com.portfolio.pocketwise.category.dto;

import com.portfolio.pocketwise.category.BudgetGroup;
import com.portfolio.pocketwise.category.CategoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoryRequest(

        @NotBlank(message = "is required")
        @Size(max = 60, message = "must have at most 60 characters")
        String name,

        @NotNull(message = "is required (INCOME or EXPENSE)")
        CategoryType type,

        BudgetGroup budgetGroup
) {
}
