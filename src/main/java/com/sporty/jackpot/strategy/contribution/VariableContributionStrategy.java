package com.sporty.jackpot.strategy.contribution;

import com.sporty.jackpot.entity.Bet;
import com.sporty.jackpot.entity.Jackpot;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Variable contribution strategy.
 * Contribution starts at baseContributionPercentage and decreases
 * at a fixed rate (contributionDecreaseRate) as the jackpot pool grows,
 * but never drops below minimumContributionPercentage.
 *
 * Formula: max(minimum, base - (poolAmount * decreaseRate))
 */
@Component
public class VariableContributionStrategy implements ContributionStrategy {

    @Override
    public BigDecimal calculate(final Bet bet, final Jackpot jackpot) {

        final double calculatedPercentage = Math.max(
                jackpot.getMinimumContributionPercentage(),
                jackpot.getBaseContributionPercentage()
                        - (jackpot.getPoolAmount().doubleValue() * jackpot.getContributionDecreaseRate())
        );

        return bet.getBetAmount()
                .multiply(BigDecimal.valueOf(calculatedPercentage / 100))
                .setScale(2, RoundingMode.HALF_UP);
    }
}