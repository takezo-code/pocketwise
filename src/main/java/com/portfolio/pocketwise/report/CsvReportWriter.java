package com.portfolio.pocketwise.report;

import com.portfolio.pocketwise.report.PeriodSummary.CategoryLine;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class CsvReportWriter {

    private static final String BOM = "﻿";
    private static final String LINE_BREAK = "\r\n";

    public byte[] write(PeriodSummary summary) {
        StringBuilder csv = new StringBuilder(BOM);
        row(csv, "Pocketwise report", summary.from() + " to " + summary.to());
        csv.append(LINE_BREAK);
        row(csv, "Metric", "Value");
        row(csv, "Income", money(summary.income()));
        row(csv, "Expenses", money(summary.expenses()));
        row(csv, "Net", money(summary.net()));
        row(csv, "Savings rate (%)", summary.savingsRate() == null ? "" : summary.savingsRate().toString());
        row(csv, "Moved to piggy banks", money(summary.movedToPiggyBanks()));
        csv.append(LINE_BREAK);
        row(csv, "Category", "Budget group", "Total", "Share of expenses (%)");
        for (CategoryLine line : summary.expensesByCategory()) {
            row(csv, line.name(), line.budgetGroup().name(), money(line.total()), String.valueOf(line.percentage()));
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static void row(StringBuilder csv, String... cells) {
        csv.append(Stream.of(cells).map(CsvReportWriter::escape).collect(Collectors.joining(",")))
                .append(LINE_BREAK);
    }

    private static String escape(String cell) {
        boolean needsQuotes = List.of(",", "\"", "\n", "\r").stream().anyMatch(cell::contains);
        return needsQuotes ? "\"" + cell.replace("\"", "\"\"") + "\"" : cell;
    }

    private static String money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
