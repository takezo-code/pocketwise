package com.portfolio.pocketwise.dashboard;

import com.portfolio.pocketwise.category.CategoryType;
import com.portfolio.pocketwise.report.PeriodSummary;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Stream;

public record MonthEvolution(YearMonth month, BigDecimal income, BigDecimal expenses, BigDecimal net,
                             Integer savingsRate) {

    public static List<MonthEvolution> build(YearMonth last, int months, List<MonthTotal> totals) {
        return Stream.iterate(last.minusMonths(months - 1L), month -> month.plusMonths(1))
                .limit(months)
                .map(month -> of(month, totals))
                .toList();
    }

    private static MonthEvolution of(YearMonth month, List<MonthTotal> totals) {
        BigDecimal income = totalOf(month, CategoryType.INCOME, totals);
        BigDecimal expenses = totalOf(month, CategoryType.EXPENSE, totals);
        BigDecimal net = income.subtract(expenses);
        return new MonthEvolution(month, income, expenses, net, PeriodSummary.savingsRate(net, income));
    }

    private static BigDecimal totalOf(YearMonth month, CategoryType type, List<MonthTotal> totals) {
        return totals.stream()
                .filter(total -> total.year() == month.getYear() && total.month() == month.getMonthValue())
                .filter(total -> total.type() == type)
                .map(MonthTotal::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
