package com.portfolio.pocketwise.fixedexpense.dto;

import com.portfolio.pocketwise.fixedexpense.FixedExpense;
import com.portfolio.pocketwise.shared.dto.Reference;

import java.math.BigDecimal;

public record FixedExpenseResponse(Long id, String name, BigDecimal expectedAmount, int dueDay, Reference category) {

    public static FixedExpenseResponse from(FixedExpense expense) {
        return new FixedExpenseResponse(
                expense.getId(),
                expense.getName(),
                expense.getExpectedAmount(),
                expense.getDueDay(),
                new Reference(expense.getCategory().getId(), expense.getCategory().getName()));
    }
}
