package com.portfolio.pocketwise.dashboard;

import com.portfolio.pocketwise.budget.BudgetPlan;
import com.portfolio.pocketwise.budget.BudgetPreset;
import com.portfolio.pocketwise.category.BudgetGroup;
import com.portfolio.pocketwise.dashboard.BudgetLine.Bucket;
import com.portfolio.pocketwise.report.CategoryTotal;

import java.math.BigDecimal;
import java.util.List;

public record BudgetComparison(BudgetPreset preset, BigDecimal plannedIncome, List<BudgetLine> lines) {

    public static BudgetComparison calculate(BudgetPreset preset, BudgetPlan plan, BigDecimal plannedIncome,
                                             List<CategoryTotal> expenses, BigDecimal net) {
        BigDecimal needs = spentIn(BudgetGroup.NEEDS, expenses);
        BigDecimal wants = spentIn(BudgetGroup.WANTS, expenses);
        BigDecimal saved = net.max(BigDecimal.ZERO);

        return new BudgetComparison(preset, plannedIncome, List.of(
                line(Bucket.NEEDS, plan.needsPercent(), plan, plannedIncome, needs),
                line(Bucket.WANTS, plan.wantsPercent(), plan, plannedIncome, wants),
                line(Bucket.SAVINGS, plan.savingsPercent(), plan, plannedIncome, saved)));
    }

    private static BudgetLine line(Bucket bucket, int percent, BudgetPlan plan, BigDecimal income, BigDecimal actual) {
        return BudgetLine.of(bucket, percent, plan.amountFor(percent, income), actual);
    }

    private static BigDecimal spentIn(BudgetGroup group, List<CategoryTotal> expenses) {
        return expenses.stream()
                .filter(total -> total.budgetGroup() == group)
                .map(CategoryTotal::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
