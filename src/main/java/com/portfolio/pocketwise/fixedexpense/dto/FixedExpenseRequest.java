package com.portfolio.pocketwise.fixedexpense.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record FixedExpenseRequest(

        @NotBlank(message = "Campo obrigatório")
        @Size(max = 60, message = "Use no máximo 60 caracteres")
        String name,

        @NotNull(message = "Campo obrigatório")
        @Positive(message = "Precisa ser maior que zero")
        @Digits(integer = 17, fraction = 2, message = "Use no máximo 2 casas decimais")
        BigDecimal expectedAmount,

        @NotNull(message = "Campo obrigatório")
        @Min(value = 1, message = "Use um dia entre 1 e 31")
        @Max(value = 31, message = "Use um dia entre 1 e 31")
        Integer dueDay,

        @NotNull(message = "Campo obrigatório")
        Long categoryId
) {
}
