package com.portfolio.pocketwise.entry.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EntryRequest(

        @NotBlank(message = "Campo obrigatório")
        @Size(max = 120, message = "Use no máximo 120 caracteres")
        String description,

        @NotNull(message = "Campo obrigatório")
        @Positive(message = "Precisa ser maior que zero")
        @Digits(integer = 17, fraction = 2, message = "Use no máximo 2 casas decimais")
        BigDecimal amount,

        @NotNull(message = "Campo obrigatório (aaaa-MM-dd)")
        LocalDate date,

        @NotNull(message = "Campo obrigatório")
        Long categoryId
) {
}
