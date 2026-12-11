package com.portfolio.pocketwise.report;

import com.portfolio.pocketwise.category.BudgetGroup;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PeriodSummaryTest {

    private static final LocalDate FROM = LocalDate.of(2027, 1, 1);
    private static final LocalDate TO = LocalDate.of(2027, 1, 31);

    @Test
    @DisplayName("calculates net, savings rate and each category share of expenses")
    void calculates() {
        PeriodSummary summary = PeriodSummary.calculate(FROM, TO,
                new BigDecimal("5000.00"), new BigDecimal("3000.00"), new BigDecimal("500.00"),
                List.of(new CategoryTotal(1L, "Housing", BudgetGroup.NEEDS, new BigDecimal("2000.00")),
                        new CategoryTotal(2L, "Restaurants", BudgetGroup.WANTS, new BigDecimal("1000.00"))));

        assertThat(summary.net()).isEqualByComparingTo("2000.00");
        assertThat(summary.savingsRate()).isEqualTo(40);
        assertThat(summary.expensesByCategory())
                .extracting(PeriodSummary.CategoryLine::percentage)
                .containsExactly(67, 33);
    }

    @Test
    @DisplayName("has no savings rate without income and can be negative when spending more")
    void edgeCases() {
        assertThat(PeriodSummary.calculate(FROM, TO, BigDecimal.ZERO, new BigDecimal("10.00"),
                BigDecimal.ZERO, List.of()).savingsRate()).isNull();
        assertThat(PeriodSummary.savingsRate(new BigDecimal("-500.00"), new BigDecimal("2000.00"))).isEqualTo(-25);
    }

    @Test
    @DisplayName("writes a CSV with the summary and quotes cells that contain commas")
    void writesCsv() {
        PeriodSummary summary = PeriodSummary.calculate(FROM, TO,
                new BigDecimal("1000"), new BigDecimal("250.5"), BigDecimal.ZERO,
                List.of(new CategoryTotal(1L, "Bars, pubs", BudgetGroup.WANTS, new BigDecimal("250.5"))));

        String csv = new String(new CsvReportWriter().write(summary), StandardCharsets.UTF_8);

        assertThat(csv).startsWith("﻿Relatório Pocketwise,2027-01-01 a 2027-01-31");
        assertThat(csv).contains("Despesas,250.50\r\n");
        assertThat(csv).contains("\"Bars, pubs\",Desejo,250.50,100\r\n");
    }
}
