package com.portfolio.pocketwise.fixedexpense.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

public record PaymentRequest(

        @NotNull(message = "Campo obrigatório (aaaa-MM)")
        YearMonth month,

        @Positive(message = "Precisa ser maior que zero")
        @Digits(integer = 17, fraction = 2, message = "Use no máximo 2 casas decimais")
        BigDecimal amount,

        LocalDate paidOn
) {
}
