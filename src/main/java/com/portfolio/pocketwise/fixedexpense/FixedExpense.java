package com.portfolio.pocketwise.fixedexpense;

import com.portfolio.pocketwise.category.Category;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;

@Entity
@Table(name = "fixed_expenses")
public class FixedExpense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String name;

    @Column(name = "expected_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal expectedAmount;

    @Column(name = "due_day", nullable = false)
    private short dueDay;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected FixedExpense() {
    }

    public FixedExpense(String name, BigDecimal expectedAmount, int dueDay, Category category) {
        update(name, expectedAmount, dueDay, category);
        this.createdAt = Instant.now();
    }

    public void update(String name, BigDecimal expectedAmount, int dueDay, Category category) {
        this.name = name.trim();
        this.expectedAmount = expectedAmount;
        this.dueDay = (short) dueDay;
        this.category = category;
    }

    public LocalDate dueDateIn(YearMonth month) {
        return month.atDay(Math.min(dueDay, month.lengthOfMonth()));
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getExpectedAmount() {
        return expectedAmount;
    }

    public int getDueDay() {
        return dueDay;
    }

    public Category getCategory() {
        return category;
    }
}
