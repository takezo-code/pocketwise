package com.portfolio.pocketwise.budget;

import com.portfolio.pocketwise.category.BudgetGroup;
import com.portfolio.pocketwise.shared.exception.InvalidRequestException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BudgetPlanTest {

    @ParameterizedTest
    @EnumSource(value = BudgetPreset.class, names = "CUSTOM", mode = EnumSource.Mode.EXCLUDE)
    @DisplayName("every ready-made preset adds up to 100%")
    void presetsAddUpToHundred(BudgetPreset preset) {
        BudgetPlan plan = preset.plan().orElseThrow();

        assertThat(plan.needsPercent() + plan.wantsPercent() + plan.savingsPercent()).isEqualTo(100);
    }

    @Test
    @DisplayName("refuses percentages that do not add up to 100")
    void refusesWrongTotal() {
        assertThatThrownBy(() -> new BudgetPlan(50, 30, 30))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessage("Os percentuais do orçamento precisam somar 100");
    }

    @Test
    @DisplayName("refuses negative percentages")
    void refusesNegative() {
        assertThatThrownBy(() -> new BudgetPlan(110, -10, 0)).isInstanceOf(InvalidRequestException.class);
    }

    @Test
    @DisplayName("splits an income by group, rounded to the cent")
    void amounts() {
        BudgetPlan plan = new BudgetPlan(50, 30, 20);
        BigDecimal income = new BigDecimal("4567.89");

        assertThat(plan.amountFor(plan.percentOf(BudgetGroup.NEEDS), income)).isEqualByComparingTo("2283.95");
        assertThat(plan.amountFor(plan.percentOf(BudgetGroup.WANTS), income)).isEqualByComparingTo("1370.37");
        assertThat(plan.amountFor(plan.savingsPercent(), income)).isEqualByComparingTo("913.58");
    }
}
