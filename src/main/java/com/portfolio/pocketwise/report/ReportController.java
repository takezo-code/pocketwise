package com.portfolio.pocketwise.report;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports", description = "Period summary and spending by category, as JSON or CSV")
public class ReportController {

    private static final MediaType TEXT_CSV = new MediaType("text", "csv", StandardCharsets.UTF_8);

    private final ReportService service;
    private final CsvReportWriter csvWriter;

    public ReportController(ReportService service, CsvReportWriter csvWriter) {
        this.service = service;
        this.csvWriter = csvWriter;
    }

    @GetMapping("/summary")
    @Operation(summary = "Summary of a period (defaults to the current month)")
    public PeriodSummary summary(@RequestParam(required = false) LocalDate from,
                                 @RequestParam(required = false) LocalDate to) {
        return service.summary(from, to);
    }

    @GetMapping("/summary.csv")
    @Operation(summary = "Download the period summary as CSV")
    public ResponseEntity<byte[]> csv(@RequestParam(required = false) LocalDate from,
                                      @RequestParam(required = false) LocalDate to) {
        PeriodSummary summary = service.summary(from, to);
        return download(csvWriter.write(summary), TEXT_CSV, fileName(summary, "csv"));
    }

    static ResponseEntity<byte[]> download(byte[] body, MediaType type, String fileName) {
        return ResponseEntity.ok()
                .contentType(type)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(fileName).build().toString())
                .body(body);
    }

    static String fileName(PeriodSummary summary, String extension) {
        return "pocketwise-report-%s-to-%s.%s".formatted(summary.from(), summary.to(), extension);
    }
}
