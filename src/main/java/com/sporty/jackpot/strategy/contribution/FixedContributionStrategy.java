
package com.sporty.jackpot.strategy.contribution;

import com.sporty.jackpot.entity.Bet;
import com.sporty.jackpot.entity.Jackpot;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Fixed contribution strategy.
 * Contributes a fixed percentage of the bet amount to the jackpot pool.
 * The percentage is configured per jackpot via fixedContributionPercentage.
 */
@Component
public class FixedContributionStrategy implements ContributionStrategy {

    @Override
    public BigDecimal calculate(Bet bet, Jackpot jackpot) {

        return bet.getBetAmount()
                .multiply(
                        BigDecimal.valueOf(
                                jackpot.getFixedContributionPercentage() / 100
                        )
                )
                .setScale(2, RoundingMode.HALF_UP);
    }
}
