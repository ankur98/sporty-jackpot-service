package com.sporty.jackpot.strategy.reward;

import com.sporty.jackpot.enums.RewardType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RewardStrategyFactory {

    private final FixedRewardStrategy fixedRewardStrategy;

    private final VariableRewardStrategy variableRewardStrategy;

    public RewardStrategy getStrategy(final RewardType rewardType) {

        return switch (rewardType) {

            case FIXED -> fixedRewardStrategy;

            case VARIABLE -> variableRewardStrategy;
        };
    }
}