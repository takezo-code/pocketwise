package com.portfolio.pocketwise.budget;

import java.util.Optional;

public enum BudgetPreset {

    FIFTY_THIRTY_TWENTY("50/30/20", new BudgetPlan(50, 30, 20)),
    SIXTY_THIRTY_TEN("60/30/10", new BudgetPlan(60, 30, 10)),
    SEVENTY_TWENTY_TEN("70/20/10", new BudgetPlan(70, 20, 10)),
    CUSTOM("Personalizado", null);

    private final String label;
    private final BudgetPlan plan;

    BudgetPreset(String label, BudgetPlan plan) {
        this.label = label;
        this.plan = plan;
    }

    public String label() {
        return label;
    }

    public Optional<BudgetPlan> plan() {
        return Optional.ofNullable(plan);
    }
}
