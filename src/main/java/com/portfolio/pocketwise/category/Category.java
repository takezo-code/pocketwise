package com.portfolio.pocketwise.category;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private CategoryType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "budget_group", length = 10)
    private BudgetGroup budgetGroup;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Category() {
    }

    public Category(String name, CategoryType type, BudgetGroup budgetGroup) {
        apply(name, type, budgetGroup);
        this.createdAt = Instant.now();
    }

    public void update(String name, CategoryType type, BudgetGroup budgetGroup) {
        apply(name, type, budgetGroup);
    }

    public boolean isExpense() {
        return type == CategoryType.EXPENSE;
    }

    private void apply(String name, CategoryType type, BudgetGroup budgetGroup) {
        this.name = name.trim();
        this.type = type;
        this.budgetGroup = type == CategoryType.EXPENSE ? budgetGroup : null;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public CategoryType getType() {
        return type;
    }

    public BudgetGroup getBudgetGroup() {
        return budgetGroup;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
