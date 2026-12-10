package com.portfolio.pocketwise.dashboard;

public record Alert(Level level, Type type, String message) {

    public enum Level {
        DANGER,
        WARNING
    }

    public enum Type {
        NEGATIVE_BALANCE,
        FIXED_EXPENSE_OVERDUE,
        FIXED_EXPENSE_DUE_SOON,
        OVER_BUDGET,
        NEAR_BUDGET
    }
}
