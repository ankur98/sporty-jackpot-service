package com.sporty.jackpot.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RewardEvaluationRequest {

    @NotBlank
    private String betId;
}