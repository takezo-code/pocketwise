package com.portfolio.pocketwise.piggybank;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

public record PiggyBankProgress(
        BigDecimal saved,
        BigDecimal remaining,
        int percentage,
        Integer monthsLeft,
        BigDecimal monthlyNeeded,
        boolean completed
) {

    public static PiggyBankProgress calculate(BigDecimal saved, BigDecimal target, LocalDate targetDate,
                                              LocalDate today) {
        BigDecimal remaining = target.subtract(saved).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        int percentage = saved.multiply(BigDecimal.valueOf(100))
                .divide(target, 0, RoundingMode.DOWN)
                .min(BigDecimal.valueOf(100))
                .intValue();
        boolean completed = remaining.signum() == 0;

        if (targetDate == null) {
            return new PiggyBankProgress(saved, remaining, percentage, null, null, completed);
        }

        long months = ChronoUnit.MONTHS.between(YearMonth.from(today), YearMonth.from(targetDate)) + 1;
        int monthsLeft = (int) Math.max(months, 0);
        BigDecimal monthlyNeeded = completed || monthsLeft == 0
                ? remaining
                : remaining.divide(BigDecimal.valueOf(monthsLeft), 2, RoundingMode.UP);

        return new PiggyBankProgress(saved, remaining, percentage, monthsLeft, monthlyNeeded, completed);
    }
}
