
package com.sporty.jackpot.strategy.contribution;

import com.sporty.jackpot.entity.Bet;
import com.sporty.jackpot.entity.Jackpot;

import java.math.BigDecimal;

public interface ContributionStrategy {

    BigDecimal calculate(Bet bet, Jackpot jackpot);
}
