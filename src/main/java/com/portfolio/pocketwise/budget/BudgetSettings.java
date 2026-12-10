package com.portfolio.pocketwise.budget;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "budget_settings")
public class BudgetSettings {

    public static final short SINGLETON_ID = 1;

    @Id
    private Short id;

    @Column(name = "monthly_income", nullable = false, precision = 19, scale = 2)
    private BigDecimal monthlyIncome;

    @Column(name = "initial_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal initialBalance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private BudgetPreset preset;

    @Column(name = "needs_percent", nullable = false)
    private short needsPercent;

    @Column(name = "wants_percent", nullable = false)
    private short wantsPercent;

    @Column(name = "savings_percent", nullable = false)
    private short savingsPercent;

    @Column(name = "onboarding_completed", nullable = false)
    private boolean onboardingCompleted;

    protected BudgetSettings() {
    }

    public void completeOnboarding(BigDecimal monthlyIncome, BigDecimal initialBalance,
                                   BudgetPreset preset, BudgetPlan plan) {
        this.monthlyIncome = monthlyIncome;
        this.initialBalance = initialBalance;
        this.preset = preset;
        this.needsPercent = (short) plan.needsPercent();
        this.wantsPercent = (short) plan.wantsPercent();
        this.savingsPercent = (short) plan.savingsPercent();
        this.onboardingCompleted = true;
    }

    public BudgetPlan plan() {
        return new BudgetPlan(needsPercent, wantsPercent, savingsPercent);
    }

    public BigDecimal getMonthlyIncome() {
        return monthlyIncome;
    }

    public BigDecimal getInitialBalance() {
        return initialBalance;
    }

    public BudgetPreset getPreset() {
        return preset;
    }

    public boolean isOnboardingCompleted() {
        return onboardingCompleted;
    }
}
