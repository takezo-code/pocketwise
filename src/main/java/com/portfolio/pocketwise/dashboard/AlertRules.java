package com.portfolio.pocketwise.dashboard;

import com.portfolio.pocketwise.dashboard.Alert.Level;
import com.portfolio.pocketwise.dashboard.Alert.Type;
import com.portfolio.pocketwise.fixedexpense.PaymentStatus;
import com.portfolio.pocketwise.fixedexpense.dto.MonthlyFixedExpense;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class AlertRules {

    static final int DUE_SOON_DAYS = 5;
    static final int NEAR_BUDGET_USAGE = 90;

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd/MM");

    private AlertRules() {
    }

    public static List<Alert> evaluate(BigDecimal availableBalance, List<MonthlyFixedExpense> fixedExpenses,
                                       List<BudgetLine> budget, LocalDate today) {
        List<Alert> alerts = new ArrayList<>();

        if (availableBalance.signum() < 0) {
            alerts.add(new Alert(Level.DANGER, Type.NEGATIVE_BALANCE,
                    "Seu saldo disponível está negativo"));
        }

        for (MonthlyFixedExpense expense : fixedExpenses) {
            if (expense.status() == PaymentStatus.OVERDUE) {
                alerts.add(new Alert(Level.DANGER, Type.FIXED_EXPENSE_OVERDUE,
                        "%s venceu em %s".formatted(expense.name(), DAY.format(expense.dueDate()))));
            } else if (expense.status() == PaymentStatus.PENDING) {
                long days = ChronoUnit.DAYS.between(today, expense.dueDate());
                if (days >= 0 && days <= DUE_SOON_DAYS) {
                    alerts.add(new Alert(Level.WARNING, Type.FIXED_EXPENSE_DUE_SOON,
                            "%s vence %s".formatted(expense.name(), dueIn(days, expense.dueDate()))));
                }
            }
        }

        for (BudgetLine line : budget) {
            if (!line.isSpending() || line.usage() == null) {
                continue;
            }
            String bucket = switch (line.bucket()) {
                case NEEDS -> "necessidades";
                case WANTS -> "desejos";
                case SAVINGS -> "poupança";
            };
            if (line.usage() > 100) {
                alerts.add(new Alert(Level.DANGER, Type.OVER_BUDGET,
                        "Gastos com %s em %d%% do plano".formatted(bucket, line.usage())));
            } else if (line.usage() >= NEAR_BUDGET_USAGE) {
                alerts.add(new Alert(Level.WARNING, Type.NEAR_BUDGET,
                        "Gastos com %s em %d%% do plano".formatted(bucket, line.usage())));
            }
        }

        alerts.sort(Comparator.comparing(Alert::level));
        return alerts;
    }

    private static String dueIn(long days, LocalDate dueDate) {
        if (days == 0) {
            return "hoje";
        }
        if (days == 1) {
            return "amanhã";
        }
        return "em %d dias (%s)".formatted(days, DAY.format(dueDate));
    }
}
