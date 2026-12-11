package com.portfolio.pocketwise.report;

import com.portfolio.pocketwise.category.CategoryType;
import com.portfolio.pocketwise.entry.EntryRepository;
import com.portfolio.pocketwise.piggybank.PiggyBankMovementRepository;
import com.portfolio.pocketwise.shared.exception.InvalidRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final EntryRepository entryRepository;
    private final ReportRepository reportRepository;
    private final PiggyBankMovementRepository movementRepository;
    private final Clock clock;

    public ReportService(EntryRepository entryRepository, ReportRepository reportRepository,
                         PiggyBankMovementRepository movementRepository, Clock clock) {
        this.entryRepository = entryRepository;
        this.reportRepository = reportRepository;
        this.movementRepository = movementRepository;
        this.clock = clock;
    }

    public PeriodSummary summary(LocalDate from, LocalDate to) {
        YearMonth currentMonth = YearMonth.now(clock);
        LocalDate start = from != null ? from : currentMonth.atDay(1);
        LocalDate end = to != null ? to : currentMonth.atEndOfMonth();
        if (start.isAfter(end)) {
            throw new InvalidRequestException("'from' precisa ser igual ou anterior a 'to'");
        }
        return PeriodSummary.calculate(
                start,
                end,
                entryRepository.sumByTypeBetween(CategoryType.INCOME, start, end),
                entryRepository.sumByTypeBetween(CategoryType.EXPENSE, start, end),
                movementRepository.netSavedBetween(start, end),
                reportRepository.expensesByCategory(start, end));
    }
}
