package com.portfolio.pocketwise.category;

import com.portfolio.pocketwise.category.dto.CategoryRequest;
import com.portfolio.pocketwise.category.dto.CategoryResponse;
import com.portfolio.pocketwise.entry.EntryRepository;
import com.portfolio.pocketwise.fixedexpense.FixedExpenseRepository;
import com.portfolio.pocketwise.shared.exception.BusinessRuleException;
import com.portfolio.pocketwise.shared.exception.InvalidRequestException;
import com.portfolio.pocketwise.shared.exception.ResourceNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private static final Sort BY_NAME = Sort.by("name");

    private final CategoryRepository repository;
    private final EntryRepository entryRepository;
    private final FixedExpenseRepository fixedExpenseRepository;

    public CategoryService(CategoryRepository repository, EntryRepository entryRepository,
                           FixedExpenseRepository fixedExpenseRepository) {
        this.repository = repository;
        this.entryRepository = entryRepository;
        this.fixedExpenseRepository = fixedExpenseRepository;
    }

    public List<CategoryResponse> list(CategoryType type) {
        List<Category> categories = type == null
                ? repository.findAll(BY_NAME)
                : repository.findByType(type, BY_NAME);
        return categories.stream().map(CategoryResponse::from).toList();
    }

    public CategoryResponse findById(Long id) {
        return CategoryResponse.from(findEntity(id));
    }

    public Category findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("categoria", id));
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        validateGroup(request);
        if (repository.existsByNameIgnoreCaseAndType(request.name().trim(), request.type())) {
            throw duplicateName(request);
        }
        Category category = new Category(request.name(), request.type(), request.budgetGroup());
        return CategoryResponse.from(repository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        validateGroup(request);
        Category category = findEntity(id);
        if (repository.existsByNameIgnoreCaseAndTypeAndIdNot(request.name().trim(), request.type(), id)) {
            throw duplicateName(request);
        }
        category.update(request.name(), request.type(), request.budgetGroup());
        return CategoryResponse.from(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = findEntity(id);
        if (entryRepository.existsByCategoryId(id)) {
            throw new BusinessRuleException(
                    "A categoria '%s' tem lançamentos e não pode ser excluída".formatted(category.getName()));
        }
        if (fixedExpenseRepository.existsByCategoryId(id)) {
            throw new BusinessRuleException(
                    "A categoria '%s' é usada por gastos fixos e não pode ser excluída".formatted(category.getName()));
        }
        repository.delete(category);
    }

    private static void validateGroup(CategoryRequest request) {
        if (request.type() == CategoryType.EXPENSE && request.budgetGroup() == null) {
            throw new InvalidRequestException("Categorias de despesa precisam de um grupo do orçamento (NEEDS ou WANTS)");
        }
        if (request.type() == CategoryType.INCOME && request.budgetGroup() != null) {
            throw new InvalidRequestException("Categorias de receita não têm grupo do orçamento");
        }
    }

    private static BusinessRuleException duplicateName(CategoryRequest request) {
        return new BusinessRuleException("Já existe uma categoria '%s' do tipo %s"
                .formatted(request.name().trim(), request.type()));
    }
}
