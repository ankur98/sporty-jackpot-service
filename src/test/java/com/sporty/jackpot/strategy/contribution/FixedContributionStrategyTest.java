package com.sporty.jackpot.strategy.contribution;

import com.sporty.jackpot.entity.Bet;
import com.sporty.jackpot.entity.Jackpot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class FixedContributionStrategyTest {

    private FixedContributionStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new FixedContributionStrategy();
    }

    @Test
    void calculate_shouldReturnFixedPercentageOfBetAmount() {

        final Bet bet = Bet.builder()
                .betAmount(new BigDecimal("100.00"))
                .build();

        final Jackpot jackpot = Jackpot.builder()
                .fixedContributionPercentage(5.0)
                .build();

        final BigDecimal result = strategy.calculate(bet, jackpot);

        assertThat(result).isEqualByComparingTo(new BigDecimal("5.00"));
    }

    @Test
    void calculate_shouldRoundHalfUp() {

        final Bet bet = Bet.builder()
                .betAmount(new BigDecimal("10.00"))
                .build();

        final Jackpot jackpot = Jackpot.builder()
                .fixedContributionPercentage(3.0)
                .build();

        final BigDecimal result = strategy.calculate(bet, jackpot);

        assertThat(result).isEqualByComparingTo(new BigDecimal("0.30"));
    }

    @Test
    void calculate_shouldScaleToTwoDecimalPlaces() {

        final Bet bet = Bet.builder()
                .betAmount(new BigDecimal("33.33"))
                .build();

        final Jackpot jackpot = Jackpot.builder()
                .fixedContributionPercentage(10.0)
                .build();

        final BigDecimal result = strategy.calculate(bet, jackpot);

        assertThat(result.scale()).isEqualTo(2);
    }
}
