package com.portfolio.pocketwise.balance;

import java.math.BigDecimal;

public record BalanceResponse(BigDecimal available, BigDecimal saved, BigDecimal total) {

    public static BalanceResponse of(BigDecimal available, BigDecimal saved) {
        return new BalanceResponse(available, saved, available.add(saved));
    }
}
