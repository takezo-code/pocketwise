package com.portfolio.pocketwise.entry;

import com.portfolio.pocketwise.category.Category;
import com.portfolio.pocketwise.category.CategoryService;
import com.portfolio.pocketwise.category.CategoryType;
import com.portfolio.pocketwise.entry.dto.EntryRequest;
import com.portfolio.pocketwise.entry.dto.EntryResponse;
import com.portfolio.pocketwise.shared.exception.InvalidRequestException;
import com.portfolio.pocketwise.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class EntryService {

    private final EntryRepository repository;
    private final CategoryService categoryService;
    private final Clock clock;

    public EntryService(EntryRepository repository, CategoryService categoryService, Clock clock) {
        this.repository = repository;
        this.categoryService = categoryService;
        this.clock = clock;
    }

    public List<EntryResponse> search(LocalDate from, LocalDate to, Long categoryId, CategoryType type) {
        YearMonth currentMonth = YearMonth.now(clock);
        LocalDate start = from != null ? from : currentMonth.atDay(1);
        LocalDate end = to != null ? to : currentMonth.atEndOfMonth();
        if (start.isAfter(end)) {
            throw new InvalidRequestException("'from' precisa ser igual ou anterior a 'to'");
        }
        return repository.search(start, end, categoryId, type).stream().map(EntryResponse::from).toList();
    }

    public EntryResponse findById(Long id) {
        return EntryResponse.from(findEntity(id));
    }

    @Transactional
    public EntryResponse create(EntryRequest request) {
        Category category = categoryService.findEntity(request.categoryId());
        Entry entry = new Entry(request.description(), request.amount(), request.date(), category);
        return EntryResponse.from(repository.save(entry));
    }

    @Transactional
    public EntryResponse update(Long id, EntryRequest request) {
        Entry entry = findEntity(id);
        Category category = categoryService.findEntity(request.categoryId());
        entry.update(request.description(), request.amount(), request.date(), category);
        return EntryResponse.from(entry);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findEntity(id));
    }

    private Entry findEntity(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("lançamento", id));
    }
}
