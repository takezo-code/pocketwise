package com.portfolio.pocketwise.report;

import com.portfolio.pocketwise.category.BudgetGroup;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

public record PeriodSummary(
        LocalDate from,
        LocalDate to,
        BigDecimal income,
        BigDecimal expenses,
        BigDecimal net,
        Integer savingsRate,
        BigDecimal movedToPiggyBanks,
        List<CategoryLine> expensesByCategory
) {

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    public record CategoryLine(Long categoryId, String name, BudgetGroup budgetGroup, BigDecimal total,
                               int percentage) {
    }

    public static PeriodSummary calculate(LocalDate from, LocalDate to, BigDecimal income, BigDecimal expenses,
                                          BigDecimal movedToPiggyBanks, List<CategoryTotal> totals) {
        BigDecimal net = income.subtract(expenses);
        List<CategoryLine> lines = totals.stream()
                .map(total -> new CategoryLine(total.categoryId(), total.categoryName(), total.budgetGroup(),
                        total.total(), percentage(total.total(), expenses)))
                .toList();
        return new PeriodSummary(from, to, income, expenses, net, savingsRate(net, income), movedToPiggyBanks, lines);
    }

    public static Integer savingsRate(BigDecimal net, BigDecimal income) {
        if (income.signum() <= 0) {
            return null;
        }
        return net.multiply(ONE_HUNDRED).divide(income, 0, RoundingMode.HALF_UP).intValue();
    }

    private static int percentage(BigDecimal part, BigDecimal whole) {
        if (whole.signum() == 0) {
            return 0;
        }
        return part.multiply(ONE_HUNDRED).divide(whole, 0, RoundingMode.HALF_UP).intValue();
    }
}
