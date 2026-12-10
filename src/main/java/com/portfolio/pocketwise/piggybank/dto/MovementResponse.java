package com.portfolio.pocketwise.piggybank.dto;

import com.portfolio.pocketwise.piggybank.MovementType;
import com.portfolio.pocketwise.piggybank.PiggyBankMovement;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MovementResponse(Long id, MovementType type, BigDecimal amount, LocalDate date) {

    public static MovementResponse from(PiggyBankMovement movement) {
        return new MovementResponse(movement.getId(), movement.getType(), movement.getAmount(), movement.getDate());
    }
}
