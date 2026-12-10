package com.portfolio.pocketwise.balance;

import com.portfolio.pocketwise.budget.BudgetService;
import com.portfolio.pocketwise.category.CategoryType;
import com.portfolio.pocketwise.entry.EntryRepository;
import com.portfolio.pocketwise.piggybank.PiggyBankMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
public class BalanceService {

    private final BudgetService budgetService;
    private final EntryRepository entryRepository;
    private final PiggyBankMovementRepository movementRepository;

    public BalanceService(BudgetService budgetService, EntryRepository entryRepository,
                          PiggyBankMovementRepository movementRepository) {
        this.budgetService = budgetService;
        this.entryRepository = entryRepository;
        this.movementRepository = movementRepository;
    }

    public BalanceResponse current() {
        BigDecimal saved = movementRepository.totalSaved();
        BigDecimal available = budgetService.current().getInitialBalance()
                .add(entryRepository.sumByType(CategoryType.INCOME))
                .subtract(entryRepository.sumByType(CategoryType.EXPENSE))
                .subtract(saved);
        return BalanceResponse.of(available, saved);
    }

    public BigDecimal available() {
        return current().available();
    }
}
