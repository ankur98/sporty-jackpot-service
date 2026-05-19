package com.sporty.jackpot.strategy.reward;

import com.sporty.jackpot.entity.Jackpot;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(properties = "jackpot.testing.force-win=false")
class FixedRewardStrategyTest {

    @Autowired
    private FixedRewardStrategy strategy;

    @Test
    void isWinner_withZeroChance_shouldAlwaysReturnFalse() {

        final Jackpot jackpot = Jackpot.builder()
                .fixedRewardChancePercentage(0.0)
                .build();

        for (int i = 0; i < 100; i++) {
            assertThat(strategy.isWinner(jackpot)).isFalse();
        }
    }

    @Test
    void isWinner_withFullChance_shouldAlwaysReturnTrue() {

        final Jackpot jackpot = Jackpot.builder()
                .fixedRewardChancePercentage(100.0)
                .build();

        for (int i = 0; i < 100; i++) {
            assertThat(strategy.isWinner(jackpot)).isTrue();
        }
    }
}