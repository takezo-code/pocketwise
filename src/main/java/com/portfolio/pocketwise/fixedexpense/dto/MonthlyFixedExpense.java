package com.portfolio.pocketwise.fixedexpense.dto;

import com.portfolio.pocketwise.entry.Entry;
import com.portfolio.pocketwise.fixedexpense.FixedExpense;
import com.portfolio.pocketwise.fixedexpense.PaymentStatus;
import com.portfolio.pocketwise.shared.dto.Reference;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

public record MonthlyFixedExpense(
        Long id,
        String name,
        Reference category,
        LocalDate dueDate,
        BigDecimal expectedAmount,
        PaymentStatus status,
        BigDecimal paidAmount,
        Long entryId
) {

    public static MonthlyFixedExpense of(FixedExpense expense, Entry payment, YearMonth month, LocalDate today) {
        LocalDate dueDate = expense.dueDateIn(month);
        return new MonthlyFixedExpense(
                expense.getId(),
                expense.getName(),
                new Reference(expense.getCategory().getId(), expense.getCategory().getName()),
                dueDate,
                expense.getExpectedAmount(),
                PaymentStatus.of(payment != null, dueDate, today),
                payment != null ? payment.getAmount() : null,
                payment != null ? payment.getId() : null);
    }
}
