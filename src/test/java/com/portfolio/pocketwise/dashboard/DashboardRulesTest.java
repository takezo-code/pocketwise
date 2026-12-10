package com.portfolio.pocketwise.dashboard;

import com.portfolio.pocketwise.budget.BudgetPlan;
import com.portfolio.pocketwise.budget.BudgetPreset;
import com.portfolio.pocketwise.category.BudgetGroup;
import com.portfolio.pocketwise.category.CategoryType;
import com.portfolio.pocketwise.dashboard.Alert.Type;
import com.portfolio.pocketwise.dashboard.BudgetLine.Bucket;
import com.portfolio.pocketwise.fixedexpense.PaymentStatus;
import com.portfolio.pocketwise.fixedexpense.dto.MonthlyFixedExpense;
import com.portfolio.pocketwise.report.CategoryTotal;
import com.portfolio.pocketwise.shared.dto.Reference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DashboardRulesTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 3, 10);

    @Test
    @DisplayName("compares what was spent in each group with the plan")
    void budgetComparison() {
        BudgetComparison comparison = BudgetComparison.calculate(BudgetPreset.FIFTY_THIRTY_TWENTY,
                new BudgetPlan(50, 30, 20), new BigDecimal("4000.00"),
                List.of(new CategoryTotal(1L, "Housing", BudgetGroup.NEEDS, new BigDecimal("1500.00")),
                        new CategoryTotal(2L, "Groceries", BudgetGroup.NEEDS, new BigDecimal("300.00")),
                        new CategoryTotal(3L, "Restaurants", BudgetGroup.WANTS, new BigDecimal("1320.00"))),
                new BigDecimal("880.00"));

        assertThat(comparison.lines()).extracting(BudgetLine::bucket)
                .containsExactly(Bucket.NEEDS, Bucket.WANTS, Bucket.SAVINGS);
        assertThat(comparison.lines()).extracting(BudgetLine::planned)
                .usingElementComparator(BigDecimal::compareTo)
                .containsExactly(new BigDecimal("2000"), new BigDecimal("1200"), new BigDecimal("800"));
        assertThat(comparison.lines()).extracting(BudgetLine::usage).containsExactly(90, 110, 110);
    }

    @Test
    @DisplayName("raises alerts for negative balance, bills and groups near or over the plan")
    void alerts() {
        List<MonthlyFixedExpense> bills = List.of(
                bill("Rent", LocalDate.of(2027, 3, 5), PaymentStatus.OVERDUE),
                bill("Internet", LocalDate.of(2027, 3, 13), PaymentStatus.PENDING),
                bill("Gym", LocalDate.of(2027, 3, 25), PaymentStatus.PENDING),
                bill("Power", LocalDate.of(2027, 3, 1), PaymentStatus.PAID));
        List<BudgetLine> budget = List.of(
                BudgetLine.of(Bucket.NEEDS, 50, new BigDecimal("2000"), new BigDecimal("1900")),
                BudgetLine.of(Bucket.WANTS, 30, new BigDecimal("1200"), new BigDecimal("1300")),
                BudgetLine.of(Bucket.SAVINGS, 20, new BigDecimal("800"), BigDecimal.ZERO));

        List<Alert> alerts = AlertRules.evaluate(new BigDecimal("-10.00"), bills, budget, TODAY);

        assertThat(alerts).extracting(Alert::type).containsExactly(
                Type.NEGATIVE_BALANCE, Type.FIXED_EXPENSE_OVERDUE, Type.OVER_BUDGET,
                Type.FIXED_EXPENSE_DUE_SOON, Type.NEAR_BUDGET);
        assertThat(alerts).extracting(Alert::message).contains(
                "Rent was due on Mar 5",
                "Internet is due in 3 days (Mar 13)",
                "Wants spending is at 108% of the plan");
    }

    @Test
    @DisplayName("builds every month of the evolution, filling empty months with zero")
    void evolution() {
        List<MonthEvolution> evolution = MonthEvolution.build(YearMonth.of(2027, 2), 3, List.of(
                new MonthTotal(2027, 1, CategoryType.INCOME, new BigDecimal("3000")),
                new MonthTotal(2027, 1, CategoryType.EXPENSE, new BigDecimal("2400")),
                new MonthTotal(2027, 2, CategoryType.EXPENSE, new BigDecimal("100"))));

        assertThat(evolution).extracting(MonthEvolution::month)
                .containsExactly(YearMonth.of(2026, 12), YearMonth.of(2027, 1), YearMonth.of(2027, 2));
        assertThat(evolution.get(0).income()).isEqualByComparingTo("0");
        assertThat(evolution.get(1).savingsRate()).isEqualTo(20);
        assertThat(evolution.get(2).savingsRate()).isNull();
    }

    private static MonthlyFixedExpense bill(String name, LocalDate due, PaymentStatus status) {
        return new MonthlyFixedExpense(1L, name, new Reference(1L, "Housing"), due, new BigDecimal("100"),
                status, null, null);
    }
}
