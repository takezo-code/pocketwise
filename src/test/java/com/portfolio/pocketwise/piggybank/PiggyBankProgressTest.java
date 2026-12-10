package com.portfolio.pocketwise.piggybank;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class PiggyBankProgressTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 15);

    @Test
    @DisplayName("splits what is left across the months until the target, current month included")
    void monthlyNeeded() {
        PiggyBankProgress progress = PiggyBankProgress.calculate(
                new BigDecimal("1000.00"), new BigDecimal("4000.00"), LocalDate.of(2027, 6, 30), TODAY);

        assertThat(progress.remaining()).isEqualByComparingTo("3000.00");
        assertThat(progress.percentage()).isEqualTo(25);
        assertThat(progress.monthsLeft()).isEqualTo(6);
        assertThat(progress.monthlyNeeded()).isEqualByComparingTo("500.00");
    }

    @Test
    @DisplayName("rounds the monthly amount up so the target is reached")
    void roundsUp() {
        PiggyBankProgress progress = PiggyBankProgress.calculate(
                BigDecimal.ZERO, new BigDecimal("100.00"), LocalDate.of(2027, 3, 1), TODAY);

        assertThat(progress.monthlyNeeded()).isEqualByComparingTo("33.34");
    }

    @Test
    @DisplayName("a past target date asks for everything that is left")
    void pastTarget() {
        PiggyBankProgress progress = PiggyBankProgress.calculate(
                new BigDecimal("200.00"), new BigDecimal("500.00"), LocalDate.of(2026, 10, 1), TODAY);

        assertThat(progress.monthsLeft()).isZero();
        assertThat(progress.monthlyNeeded()).isEqualByComparingTo("300.00");
    }

    @Test
    @DisplayName("without a target date there is no monthly amount, and extra money caps at 100%")
    void noDateAndCompleted() {
        PiggyBankProgress progress = PiggyBankProgress.calculate(
                new BigDecimal("600.00"), new BigDecimal("500.00"), null, TODAY);

        assertThat(progress.monthsLeft()).isNull();
        assertThat(progress.monthlyNeeded()).isNull();
        assertThat(progress.percentage()).isEqualTo(100);
        assertThat(progress.remaining()).isEqualByComparingTo("0.00");
        assertThat(progress.completed()).isTrue();
    }
}
