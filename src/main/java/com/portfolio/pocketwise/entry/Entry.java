package com.portfolio.pocketwise.entry;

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
@Table(name = "entries")
public class Entry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String description;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate date;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "fixed_expense_id")
    private Long fixedExpenseId;

    @Column(name = "reference_month")
    private LocalDate referenceMonth;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Entry() {
    }

    public Entry(String description, BigDecimal amount, LocalDate date, Category category) {
        update(description, amount, date, category);
        this.createdAt = Instant.now();
    }

    public static Entry fixedExpensePayment(String description, BigDecimal amount, LocalDate date,
                                            Category category, Long fixedExpenseId, YearMonth month) {
        Entry entry = new Entry(description, amount, date, category);
        entry.fixedExpenseId = fixedExpenseId;
        entry.referenceMonth = month.atDay(1);
        return entry;
    }

    public void update(String description, BigDecimal amount, LocalDate date, Category category) {
        this.description = description.trim();
        this.amount = amount;
        this.date = date;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public Category getCategory() {
        return category;
    }

    public Long getFixedExpenseId() {
        return fixedExpenseId;
    }
}
