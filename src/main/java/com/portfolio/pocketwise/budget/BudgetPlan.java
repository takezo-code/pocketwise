package com.portfolio.pocketwise.budget;

import com.portfolio.pocketwise.category.BudgetGroup;
import com.portfolio.pocketwise.shared.exception.InvalidRequestException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record BudgetPlan(int needsPercent, int wantsPercent, int savingsPercent) {

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    public BudgetPlan {
        if (needsPercent < 0 || wantsPercent < 0 || savingsPercent < 0) {
            throw new InvalidRequestException("Os percentuais do orçamento não podem ser negativos");
        }
        if (needsPercent + wantsPercent + savingsPercent != 100) {
            throw new InvalidRequestException("Os percentuais do orçamento precisam somar 100");
        }
    }

    public int percentOf(BudgetGroup group) {
        return switch (group) {
            case NEEDS -> needsPercent;
            case WANTS -> wantsPercent;
        };
    }

    public BigDecimal amountFor(int percent, BigDecimal income) {
        return income.multiply(BigDecimal.valueOf(percent)).divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
    }
}
