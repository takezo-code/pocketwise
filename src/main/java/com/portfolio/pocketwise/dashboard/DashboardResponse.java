package com.portfolio.pocketwise.dashboard;

import com.portfolio.pocketwise.balance.BalanceResponse;
import com.portfolio.pocketwise.fixedexpense.dto.MonthlyFixedExpense;
import com.portfolio.pocketwise.report.PeriodSummary;

import java.time.YearMonth;
import java.util.List;

public record DashboardResponse(
        YearMonth month,
        BalanceResponse balance,
        PeriodSummary summary,
        BudgetComparison budget,
        List<MonthEvolution> evolution,
        List<MonthlyFixedExpense> fixedExpenses,
        List<Alert> alerts
) {
}
