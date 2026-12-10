package com.portfolio.pocketwise.dashboard;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record BudgetLine(Bucket bucket, int percent, BigDecimal planned, BigDecimal actual, Integer usage) {

    public enum Bucket {
        NEEDS,
        WANTS,
        SAVINGS
    }

    public static BudgetLine of(Bucket bucket, int percent, BigDecimal planned, BigDecimal actual) {
        Integer usage = planned.signum() > 0
                ? actual.multiply(BigDecimal.valueOf(100)).divide(planned, 0, RoundingMode.HALF_UP).intValue()
                : null;
        return new BudgetLine(bucket, percent, planned, actual, usage);
    }

    public boolean isSpending() {
        return bucket != Bucket.SAVINGS;
    }
}
