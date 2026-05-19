package com.sporty.jackpot.strategy.reward;

import com.sporty.jackpot.entity.Jackpot;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class VariableRewardStrategy implements RewardStrategy {

    @Value("${jackpot.testing.force-win:false}")
    private boolean forceWin;

    @Override
    public boolean isWinner(final Jackpot jackpot) {

        if (forceWin) {
            return true;
        }

        if (jackpot.getPoolAmount().compareTo(jackpot.getRewardMaxPoolThreshold()) >= 0) {
            return true;
        }

        final double dynamicWinningChance =
                jackpot.getBaseRewardChancePercentage()
                        + (jackpot.getPoolAmount().doubleValue() * jackpot.getRewardIncreaseRate());

        final double randomNumber = Math.random() * 100;

        return randomNumber <= dynamicWinningChance;
    }
}