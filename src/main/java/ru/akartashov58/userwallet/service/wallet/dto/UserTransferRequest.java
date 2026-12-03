package ru.akartashov58.userwallet.service.wallet.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record UserTransferRequest(

        @NotNull
        Long to,
        @Positive
        BigDecimal value
) { }
