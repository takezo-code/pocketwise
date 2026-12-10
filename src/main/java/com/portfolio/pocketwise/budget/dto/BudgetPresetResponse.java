package com.portfolio.pocketwise.budget.dto;

import com.portfolio.pocketwise.budget.BudgetPreset;

public record BudgetPresetResponse(
        BudgetPreset preset,
        String label,
        Integer needsPercent,
        Integer wantsPercent,
        Integer savingsPercent
) {

    public static BudgetPresetResponse from(BudgetPreset preset) {
        return preset.plan()
                .map(plan -> new BudgetPresetResponse(preset, preset.label(),
                        plan.needsPercent(), plan.wantsPercent(), plan.savingsPercent()))
                .orElseGet(() -> new BudgetPresetResponse(preset, preset.label(), null, null, null));
    }
}
