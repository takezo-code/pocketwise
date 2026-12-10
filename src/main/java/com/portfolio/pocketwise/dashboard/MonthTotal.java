package com.portfolio.pocketwise.dashboard;

import com.portfolio.pocketwise.category.CategoryType;

import java.math.BigDecimal;

public record MonthTotal(Integer year, Integer month, CategoryType type, BigDecimal total) {
}
