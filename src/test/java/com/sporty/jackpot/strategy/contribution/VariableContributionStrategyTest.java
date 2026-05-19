package com.sporty.jackpot.strategy.contribution;

import com.sporty.jackpot.entity.Bet;
import com.sporty.jackpot.entity.Jackpot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class VariableContributionStrategyTest {

    private VariableContributionStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new VariableContributionStrategy();
    }

    @Test
    void calculate_shouldUseBasePercentageWhenPoolIsZero() {

        final Bet bet = Bet.builder()
                .betAmount(new BigDecimal("100.00"))
                .build();

        final Jackpot jackpot = Jackpot.builder()
                .poolAmount(BigDecimal.ZERO)
                .baseContributionPercentage(10.0)
                .minimumContributionPercentage(2.0)
                .contributionDecreaseRate(0.001)
                .build();

        // pool=0 → calculatedPercentage = max(2, 10 - (0 * 0.001)) = 10
        final BigDecimal result = strategy.calculate(bet, jackpot);

        assertThat(result).isEqualByComparingTo(new BigDecimal("10.00"));
    }

    @Test
    void calculate_shouldDecreasePercentageAsPoolGrows() {

        final Bet bet = Bet.builder()
                .betAmount(new BigDecimal("100.00"))
                .build();

        final Jackpot jackpot = Jackpot.builder()
                .poolAmount(new BigDecimal("1000.00"))
                .baseContributionPercentage(10.0)
                .minimumContributionPercentage(2.0)
                .contributionDecreaseRate(0.001)
                .build();

        // pool=1000 → calculatedPercentage = max(2, 10 - (1000 * 0.001)) = max(2, 9) = 9
        final BigDecimal result = strategy.calculate(bet, jackpot);

        assertThat(result).isEqualByComparingTo(new BigDecimal("9.00"));
    }

    @Test
    void calculate_shouldNotGoBelowMinimumPercentage() {

        final Bet bet = Bet.builder()
                .betAmount(new BigDecimal("100.00"))
                .build();

        final Jackpot jackpot = Jackpot.builder()
                .poolAmount(new BigDecimal("99999.00"))
                .baseContributionPercentage(10.0)
                .minimumContributionPercentage(2.0)
                .contributionDecreaseRate(0.001)
                .build();

        // pool is huge → calculatedPercentage would be negative, floored at minimum=2
        final BigDecimal result = strategy.calculate(bet, jackpot);

        assertThat(result).isEqualByComparingTo(new BigDecimal("2.00"));
    }
}
