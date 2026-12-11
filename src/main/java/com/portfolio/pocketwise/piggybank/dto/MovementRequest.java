package com.portfolio.pocketwise.piggybank.dto;

import com.portfolio.pocketwise.piggybank.MovementType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MovementRequest(

        @NotNull(message = "Campo obrigatório (DEPOSIT ou WITHDRAWAL)")
        MovementType type,

        @NotNull(message = "Campo obrigatório")
        @Positive(message = "Precisa ser maior que zero")
        @Digits(integer = 17, fraction = 2, message = "Use no máximo 2 casas decimais")
        BigDecimal amount,

        LocalDate date
) {
}
