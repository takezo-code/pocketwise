package com.portfolio.pocketwise.fixedexpense;

import com.portfolio.pocketwise.category.Category;
import com.portfolio.pocketwise.category.CategoryService;
import com.portfolio.pocketwise.entry.Entry;
import com.portfolio.pocketwise.entry.EntryRepository;
import com.portfolio.pocketwise.entry.dto.EntryResponse;
import com.portfolio.pocketwise.fixedexpense.dto.FixedExpenseRequest;
import com.portfolio.pocketwise.fixedexpense.dto.FixedExpenseResponse;
import com.portfolio.pocketwise.fixedexpense.dto.MonthlyFixedExpense;
import com.portfolio.pocketwise.fixedexpense.dto.PaymentRequest;
import com.portfolio.pocketwise.shared.exception.BusinessRuleException;
import com.portfolio.pocketwise.shared.exception.InvalidRequestException;
import com.portfolio.pocketwise.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class FixedExpenseService {

    private final FixedExpenseRepository repository;
    private final EntryRepository entryRepository;
    private final CategoryService categoryService;
    private final Clock clock;

    public FixedExpenseService(FixedExpenseRepository repository, EntryRepository entryRepository,
                               CategoryService categoryService, Clock clock) {
        this.repository = repository;
        this.entryRepository = entryRepository;
        this.categoryService = categoryService;
        this.clock = clock;
    }

    public List<FixedExpenseResponse> list() {
        return repository.findAllWithCategory().stream().map(FixedExpenseResponse::from).toList();
    }

    public FixedExpenseResponse findById(Long id) {
        return FixedExpenseResponse.from(findEntity(id));
    }

    public List<MonthlyFixedExpense> month(YearMonth month) {
        YearMonth target = month != null ? month : YearMonth.now(clock);
        LocalDate today = LocalDate.now(clock);
        Map<Long, Entry> payments = entryRepository
                .findByReferenceMonthAndFixedExpenseIdIsNotNull(target.atDay(1)).stream()
                .collect(Collectors.toMap(Entry::getFixedExpenseId, Function.identity()));

        return repository.findAllWithCategory().stream()
                .map(expense -> MonthlyFixedExpense.of(expense, payments.get(expense.getId()), target, today))
                .toList();
    }

    @Transactional
    public FixedExpenseResponse create(FixedExpenseRequest request) {
        if (repository.existsByNameIgnoreCase(request.name().trim())) {
            throw duplicateName(request);
        }
        FixedExpense expense = new FixedExpense(request.name(), request.expectedAmount(), request.dueDay(),
                expenseCategory(request.categoryId()));
        return FixedExpenseResponse.from(repository.save(expense));
    }

    @Transactional
    public FixedExpenseResponse update(Long id, FixedExpenseRequest request) {
        FixedExpense expense = findEntity(id);
        if (repository.existsByNameIgnoreCaseAndIdNot(request.name().trim(), id)) {
            throw duplicateName(request);
        }
        expense.update(request.name(), request.expectedAmount(), request.dueDay(),
                expenseCategory(request.categoryId()));
        return FixedExpenseResponse.from(expense);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findEntity(id));
    }

    @Transactional
    public EntryResponse pay(Long id, PaymentRequest request) {
        FixedExpense expense = findEntity(id);
        if (entryRepository.existsByFixedExpenseIdAndReferenceMonth(id, request.month().atDay(1))) {
            throw new BusinessRuleException("'%s' is already paid for %s".formatted(expense.getName(), request.month()));
        }
        Entry payment = Entry.fixedExpensePayment(
                expense.getName(),
                request.amount() != null ? request.amount() : expense.getExpectedAmount(),
                request.paidOn() != null ? request.paidOn() : LocalDate.now(clock),
                expense.getCategory(),
                expense.getId(),
                request.month());
        return EntryResponse.from(entryRepository.save(payment));
    }

    private FixedExpense findEntity(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Fixed expense", id));
    }

    private Category expenseCategory(Long categoryId) {
        Category category = categoryService.findEntity(categoryId);
        if (!category.isExpense()) {
            throw new InvalidRequestException("A fixed expense needs an EXPENSE category");
        }
        return category;
    }

    private static BusinessRuleException duplicateName(FixedExpenseRequest request) {
        return new BusinessRuleException("A fixed expense named '%s' already exists".formatted(request.name().trim()));
    }
}
