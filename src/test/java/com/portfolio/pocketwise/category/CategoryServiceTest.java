package com.portfolio.pocketwise.category;

import com.portfolio.pocketwise.category.dto.CategoryRequest;
import com.portfolio.pocketwise.category.dto.CategoryResponse;
import com.portfolio.pocketwise.entry.EntryRepository;
import com.portfolio.pocketwise.fixedexpense.FixedExpenseRepository;
import com.portfolio.pocketwise.shared.exception.BusinessRuleException;
import com.portfolio.pocketwise.shared.exception.InvalidRequestException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository repository;

    @Mock
    private EntryRepository entryRepository;

    @Mock
    private FixedExpenseRepository fixedExpenseRepository;

    @InjectMocks
    private CategoryService service;

    @Test
    @DisplayName("creates an expense category in a budget group")
    void createsExpenseCategory() {
        when(repository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponse response = service.create(
                new CategoryRequest("  Gym ", CategoryType.EXPENSE, BudgetGroup.WANTS));

        assertThat(response.name()).isEqualTo("Gym");
        assertThat(response.budgetGroup()).isEqualTo(BudgetGroup.WANTS);
    }

    @Test
    @DisplayName("requires a budget group for expense categories")
    void expenseNeedsGroup() {
        assertThatThrownBy(() -> service.create(new CategoryRequest("Gym", CategoryType.EXPENSE, null)))
                .isInstanceOf(InvalidRequestException.class);

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("rejects a budget group on income categories")
    void incomeHasNoGroup() {
        assertThatThrownBy(() -> service.create(
                new CategoryRequest("Bonus", CategoryType.INCOME, BudgetGroup.NEEDS)))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    @DisplayName("rejects a duplicate name within the same type")
    void rejectsDuplicate() {
        when(repository.existsByNameIgnoreCaseAndType("Groceries", CategoryType.EXPENSE)).thenReturn(true);

        assertThatThrownBy(() -> service.create(
                new CategoryRequest("Groceries", CategoryType.EXPENSE, BudgetGroup.NEEDS)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Groceries");
    }
}
