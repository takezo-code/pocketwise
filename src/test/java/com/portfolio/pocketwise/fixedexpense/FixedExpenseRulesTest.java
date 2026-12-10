package com.portfolio.pocketwise.fixedexpense;

import com.portfolio.pocketwise.category.BudgetGroup;
import com.portfolio.pocketwise.category.Category;
import com.portfolio.pocketwise.category.CategoryType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;

class FixedExpenseRulesTest {

    private final Category housing = new Category("Housing", CategoryType.EXPENSE, BudgetGroup.NEEDS);

    @Test
    @DisplayName("a due day after the end of the month falls on the last day")
    void clampsDueDay() {
        FixedExpense rent = new FixedExpense("Rent", new BigDecimal("1500.00"), 31, housing);

        assertThat(rent.dueDateIn(YearMonth.of(2027, 2))).isEqualTo(LocalDate.of(2027, 2, 28));
        assertThat(rent.dueDateIn(YearMonth.of(2028, 2))).isEqualTo(LocalDate.of(2028, 2, 29));
        assertThat(rent.dueDateIn(YearMonth.of(2027, 1))).isEqualTo(LocalDate.of(2027, 1, 31));
    }

    @Test
    @DisplayName("status is pending until the due date and overdue after it")
    void status() {
        LocalDate due = LocalDate.of(2027, 3, 10);

        assertThat(PaymentStatus.of(false, due, LocalDate.of(2027, 3, 10))).isEqualTo(PaymentStatus.PENDING);
        assertThat(PaymentStatus.of(false, due, LocalDate.of(2027, 3, 11))).isEqualTo(PaymentStatus.OVERDUE);
        assertThat(PaymentStatus.of(true, due, LocalDate.of(2027, 4, 1))).isEqualTo(PaymentStatus.PAID);
    }
}
