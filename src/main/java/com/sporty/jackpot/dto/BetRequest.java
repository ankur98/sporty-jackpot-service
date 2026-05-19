package com.sporty.jackpot.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class BetRequest {

    @NotBlank
    private String betId;

    @NotBlank
    private String userId;

    @NotNull
    private Long jackpotId;

    @NotNull
    @DecimalMin(value = "0.01", inclusive = true)
    private BigDecimal betAmount;
}