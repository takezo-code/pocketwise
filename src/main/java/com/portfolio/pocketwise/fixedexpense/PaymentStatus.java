package com.portfolio.pocketwise.fixedexpense;

import java.time.LocalDate;

public enum PaymentStatus {
    PAID,
    PENDING,
    OVERDUE;

    public static PaymentStatus of(boolean paid, LocalDate dueDate, LocalDate today) {
        if (paid) {
            return PAID;
        }
        return today.isAfter(dueDate) ? OVERDUE : PENDING;
    }
}
