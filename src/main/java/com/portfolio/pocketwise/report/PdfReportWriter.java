package com.portfolio.pocketwise.report;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.portfolio.pocketwise.report.PeriodSummary.CategoryLine;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Component
public class PdfReportWriter {

    private static final Color ACCENT = new Color(22, 101, 52);
    private static final Color HEADER_BACKGROUND = new Color(240, 253, 244);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, ACCENT);
    private final Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.DARK_GRAY);
    private final Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, ACCENT);
    private final Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
    private final Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

    public byte[] write(PeriodSummary summary) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 48, 48, 48, 48);
        PdfWriter.getInstance(document, output);
        document.open();

        document.add(new Paragraph("Relatório Pocketwise", titleFont));
        document.add(new Paragraph("%s a %s".formatted(DATE.format(summary.from()), DATE.format(summary.to())),
                subtitleFont));

        document.add(section("Resumo"));
        PdfPTable totals = table(2, 3f, 2f);
        totals.addCell(header("Indicador"));
        totals.addCell(header("Valor"));
        addRow(totals, "Receitas", money(summary.income()));
        addRow(totals, "Despesas", money(summary.expenses()));
        addRow(totals, "Saldo do período", money(summary.net()));
        addRow(totals, "Taxa de poupança", summary.savingsRate() == null ? "-" : summary.savingsRate() + "%");
        addRow(totals, "Guardado nos cofrinhos", money(summary.movedToPiggyBanks()));
        document.add(totals);

        document.add(section("Gastos por categoria"));
        if (summary.expensesByCategory().isEmpty()) {
            document.add(new Paragraph("Nenhuma despesa neste período.", cellFont));
        } else {
            PdfPTable categories = table(4, 3f, 2f, 2f, 1.2f);
            categories.addCell(header("Categoria"));
            categories.addCell(header("Grupo"));
            categories.addCell(header("Total"));
            categories.addCell(header("Participação"));
            for (CategoryLine line : summary.expensesByCategory()) {
                addRow(categories, line.name(), line.budgetGroup().label(), money(line.total()),
                        line.percentage() + "%");
            }
            document.add(categories);
        }

        document.close();
        return output.toByteArray();
    }

    private Paragraph section(String text) {
        Paragraph paragraph = new Paragraph(text, sectionFont);
        paragraph.setSpacingBefore(18);
        paragraph.setSpacingAfter(8);
        return paragraph;
    }

    private static PdfPTable table(int columns, float... widths) {
        PdfPTable table = new PdfPTable(columns);
        table.setWidthPercentage(100);
        table.setWidths(widths);
        return table;
    }

    private PdfPCell header(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, headerFont));
        cell.setBackgroundColor(HEADER_BACKGROUND);
        cell.setPadding(6);
        return cell;
    }

    private void addRow(PdfPTable table, String... values) {
        for (int index = 0; index < values.length; index++) {
            PdfPCell cell = new PdfPCell(new Phrase(values[index], cellFont));
            cell.setPadding(6);
            if (index > 0) {
                cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            }
            table.addCell(cell);
        }
    }

    private static String money(BigDecimal value) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));
        return format.format(value.setScale(2, RoundingMode.HALF_UP));
    }
}
