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
        row(csv, "Relatório Pocketwise", summary.from() + " a " + summary.to());
        csv.append(LINE_BREAK);
        row(csv, "Indicador", "Valor");
        row(csv, "Receitas", money(summary.income()));
        row(csv, "Despesas", money(summary.expenses()));
        row(csv, "Saldo do período", money(summary.net()));
        row(csv, "Taxa de poupança (%)", summary.savingsRate() == null ? "" : summary.savingsRate().toString());
        row(csv, "Guardado nos cofrinhos", money(summary.movedToPiggyBanks()));
        csv.append(LINE_BREAK);
        row(csv, "Categoria", "Grupo", "Total", "Participação nas despesas (%)");
        for (CategoryLine line : summary.expensesByCategory()) {
            row(csv, line.name(), line.budgetGroup().label(), money(line.total()), String.valueOf(line.percentage()));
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
