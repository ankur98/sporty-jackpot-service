package com.sporty.jackpot.strategy.reward;

import com.sporty.jackpot.entity.Jackpot;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(properties = "jackpot.testing.force-win=false")
class VariableRewardStrategyTest {

    @Autowired
    private VariableRewardStrategy strategy;

    @Test
    void isWinner_shouldReturnTrue_whenPoolReachesMaxThreshold() {

        final Jackpot jackpot = Jackpot.builder()
                .poolAmount(new BigDecimal("500.00"))
                .rewardMaxPoolThreshold(new BigDecimal("500.00"))
                .baseRewardChancePercentage(5.0)
                .rewardIncreaseRate(0.005)
                .build();

        // Pool == threshold → 100% chance → always wins
        assertThat(strategy.isWinner(jackpot)).isTrue();
    }

    @Test
    void isWinner_shouldReturnTrue_whenPoolExceedsMaxThreshold() {

        final Jackpot jackpot = Jackpot.builder()
                .poolAmount(new BigDecimal("999.00"))
                .rewardMaxPoolThreshold(new BigDecimal("500.00"))
                .baseRewardChancePercentage(5.0)
                .rewardIncreaseRate(0.005)
                .build();

        assertThat(strategy.isWinner(jackpot)).isTrue();
    }

    @Test
    void isWinner_withZeroBaseChanceAndSmallPool_shouldAlwaysReturnFalse() {

        final Jackpot jackpot = Jackpot.builder()
                .poolAmount(BigDecimal.ZERO)
                .rewardMaxPoolThreshold(new BigDecimal("500.00"))
                .baseRewardChancePercentage(0.0)
                .rewardIncreaseRate(0.0)
                .build();

        // 0% base + 0 increase → never wins
        for (int i = 0; i < 100; i++) {
            assertThat(strategy.isWinner(jackpot)).isFalse();
        }
    }
}
