package com.portfolio.pocketwise.entry.dto;

import com.portfolio.pocketwise.category.Category;
import com.portfolio.pocketwise.category.CategoryType;
import com.portfolio.pocketwise.entry.Entry;
import com.portfolio.pocketwise.shared.dto.Reference;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EntryResponse(
        Long id,
        String description,
        BigDecimal amount,
        LocalDate date,
        CategoryType type,
        Reference category,
        Long fixedExpenseId
) {

    public static EntryResponse from(Entry entry) {
        Category category = entry.getCategory();
        return new EntryResponse(
                entry.getId(),
                entry.getDescription(),
                entry.getAmount(),
                entry.getDate(),
                category.getType(),
                new Reference(category.getId(), category.getName()),
                entry.getFixedExpenseId());
    }
}
