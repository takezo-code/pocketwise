package com.portfolio.pocketwise.category.dto;

import com.portfolio.pocketwise.category.BudgetGroup;
import com.portfolio.pocketwise.category.Category;
import com.portfolio.pocketwise.category.CategoryType;

public record CategoryResponse(Long id, String name, CategoryType type, BudgetGroup budgetGroup) {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getType(),
                category.getBudgetGroup());
    }
}
