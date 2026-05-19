package com.sporty.jackpot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
@AllArgsConstructor
public class RewardEvaluationResponse {

    private boolean winner;

    private BigDecimal rewardAmount;

    private String message;
}