package com.portfolio.pocketwise.piggybank.dto;

import com.portfolio.pocketwise.piggybank.PiggyBank;
import com.portfolio.pocketwise.piggybank.PiggyBankProgress;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PiggyBankResponse(
        Long id,
        String name,
        BigDecimal targetAmount,
        LocalDate targetDate,
        PiggyBankProgress progress
) {

    public static PiggyBankResponse of(PiggyBank piggyBank, BigDecimal saved, LocalDate today) {
        return new PiggyBankResponse(
                piggyBank.getId(),
                piggyBank.getName(),
                piggyBank.getTargetAmount(),
                piggyBank.getTargetDate(),
                PiggyBankProgress.calculate(saved, piggyBank.getTargetAmount(), piggyBank.getTargetDate(), today));
    }
}
