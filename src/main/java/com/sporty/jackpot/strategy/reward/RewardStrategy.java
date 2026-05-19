package com.sporty.jackpot.strategy.reward;

import com.sporty.jackpot.entity.Jackpot;

public interface RewardStrategy {
    boolean isWinner(Jackpot jackpot);
}
