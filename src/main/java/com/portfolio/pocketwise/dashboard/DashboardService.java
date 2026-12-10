package com.portfolio.pocketwise.dashboard;

import com.portfolio.pocketwise.balance.BalanceResponse;
import com.portfolio.pocketwise.balance.BalanceService;
import com.portfolio.pocketwise.budget.BudgetService;
import com.portfolio.pocketwise.budget.BudgetSettings;
import com.portfolio.pocketwise.fixedexpense.FixedExpenseService;
import com.portfolio.pocketwise.fixedexpense.dto.MonthlyFixedExpense;
import com.portfolio.pocketwise.report.CategoryTotal;
import com.portfolio.pocketwise.report.PeriodSummary;
import com.portfolio.pocketwise.report.ReportRepository;
import com.portfolio.pocketwise.report.ReportService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    static final int EVOLUTION_MONTHS = 6;

    private final BalanceService balanceService;
    private final BudgetService budgetService;
    private final ReportService reportService;
    private final ReportRepository reportRepository;
    private final FixedExpenseService fixedExpenseService;
    private final DashboardRepository dashboardRepository;
    private final Clock clock;

    public DashboardService(BalanceService balanceService, BudgetService budgetService, ReportService reportService,
                            ReportRepository reportRepository, FixedExpenseService fixedExpenseService,
                            DashboardRepository dashboardRepository, Clock clock) {
        this.balanceService = balanceService;
        this.budgetService = budgetService;
        this.reportService = reportService;
        this.reportRepository = reportRepository;
        this.fixedExpenseService = fixedExpenseService;
        this.dashboardRepository = dashboardRepository;
        this.clock = clock;
    }

    public DashboardResponse dashboard(YearMonth month) {
        YearMonth target = month != null ? month : YearMonth.now(clock);
        LocalDate from = target.atDay(1);
        LocalDate to = target.atEndOfMonth();

        BalanceResponse balance = balanceService.current();
        PeriodSummary summary = reportService.summary(from, to);
        List<CategoryTotal> expenses = reportRepository.expensesByCategory(from, to);
        BudgetSettings settings = budgetService.current();
        BudgetComparison budget = BudgetComparison.calculate(settings.getPreset(), settings.plan(),
                settings.getMonthlyIncome(), expenses, summary.net());
        List<MonthEvolution> evolution = MonthEvolution.build(target, EVOLUTION_MONTHS,
                dashboardRepository.totalsByMonth(target.minusMonths(EVOLUTION_MONTHS - 1L).atDay(1), to));
        List<MonthlyFixedExpense> fixedExpenses = fixedExpenseService.month(target);
        List<Alert> alerts = AlertRules.evaluate(balance.available(), fixedExpenses, budget.lines(),
                LocalDate.now(clock));

        return new DashboardResponse(target, balance, summary, budget, evolution, fixedExpenses, alerts);
    }
}
