package com.portfolio.pocketwise.category;

public enum BudgetGroup {
    NEEDS("Necessidade"),
    WANTS("Desejo");

    private final String label;

    BudgetGroup(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
