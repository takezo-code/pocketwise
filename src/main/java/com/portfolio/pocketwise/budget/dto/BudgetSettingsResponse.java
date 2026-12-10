package com.portfolio.pocketwise.budget.dto;

import com.portfolio.pocketwise.budget.BudgetPlan;
import com.portfolio.pocketwise.budget.BudgetPreset;
import com.portfolio.pocketwise.budget.BudgetSettings;

import java.math.BigDecimal;

public record BudgetSettingsResponse(
        BigDecimal monthlyIncome,
        BigDecimal initialBalance,
        BudgetPreset preset,
        int needsPercent,
        int wantsPercent,
        int savingsPercent,
        boolean onboardingCompleted
) {

    public static BudgetSettingsResponse from(BudgetSettings settings) {
        BudgetPlan plan = settings.plan();
        return new BudgetSettingsResponse(
                settings.getMonthlyIncome(),
                settings.getInitialBalance(),
                settings.getPreset(),
                plan.needsPercent(),
                plan.wantsPercent(),
                plan.savingsPercent(),
                settings.isOnboardingCompleted());
    }
}
