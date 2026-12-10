package com.portfolio.pocketwise.report;

import com.portfolio.pocketwise.category.BudgetGroup;

import java.math.BigDecimal;

public record CategoryTotal(Long categoryId, String categoryName, BudgetGroup budgetGroup, BigDecimal total) {
}
