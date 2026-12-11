package com.portfolio.pocketwise.piggybank.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PiggyBankRequest(

        @NotBlank(message = "Campo obrigatório")
        @Size(max = 60, message = "Use no máximo 60 caracteres")
        String name,

        @NotNull(message = "Campo obrigatório")
        @Positive(message = "Precisa ser maior que zero")
        @Digits(integer = 17, fraction = 2, message = "Use no máximo 2 casas decimais")
        BigDecimal targetAmount,

        LocalDate targetDate
) {
}
