package com.sporty.jackpot.service;

import com.sporty.jackpot.dto.RewardEvaluationResponse;
import com.sporty.jackpot.entity.Bet;
import com.sporty.jackpot.entity.Jackpot;
import com.sporty.jackpot.entity.JackpotReward;
import com.sporty.jackpot.exception.BetAlreadyProcessedException;
import com.sporty.jackpot.exception.JackpotNotFoundException;
import com.sporty.jackpot.repository.BetRepository;
import com.sporty.jackpot.repository.JackpotRepository;
import com.sporty.jackpot.repository.JackpotRewardRepository;
import com.sporty.jackpot.strategy.reward.RewardStrategy;
import com.sporty.jackpot.strategy.reward.RewardStrategyFactory;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class RewardService {

    private final BetRepository betRepository;

    private final JackpotRepository jackpotRepository;

    private final JackpotRewardRepository jackpotRewardRepository;

    private final RewardStrategyFactory rewardStrategyFactory;

    @Transactional
    public RewardEvaluationResponse evaluateReward(final String betId) {

        final Bet bet = betRepository
                .findById(betId)
                .orElseThrow(() -> new RuntimeException("Bet not found for id: " + betId));

        /*
         * Idempotency — prevent the same bet from claiming a reward twice
         */
        if (jackpotRewardRepository.existsByBetId(betId)) {
            throw new BetAlreadyProcessedException(
                    "Reward already evaluated for betId: " + betId
            );
        }

        final Jackpot jackpot = jackpotRepository
                .findById(bet.getJackpotId())
                .orElseThrow(() -> new JackpotNotFoundException(
                        "Jackpot not found for id: " + bet.getJackpotId()
                ));

        final RewardStrategy rewardStrategy = rewardStrategyFactory.getStrategy(jackpot.getRewardType());

        final boolean winner = rewardStrategy.isWinner(jackpot);

        /*
         * Losing scenario
         */
        if (!winner) {
            log.info("No reward for betId={}", betId);

            return RewardEvaluationResponse.builder()
                    .winner(false)
                    .rewardAmount(BigDecimal.ZERO)
                    .message("Better luck next time")
                    .build();
        }

        /*
         * Winning scenario
         */
        final BigDecimal rewardAmount = jackpot.getPoolAmount();

        final JackpotReward jackpotReward =
                JackpotReward.builder()
                        .betId(bet.getBetId())
                        .userId(bet.getUserId())
                        .jackpotId(jackpot.getId())
                        .jackpotRewardAmount(rewardAmount)
                        .createdAt(LocalDateTime.now())
                        .build();

        jackpotRewardRepository.save(jackpotReward);

        /*
         * Reset jackpot pool to initial value
         */
        jackpot.setPoolAmount(jackpot.getInitialPoolAmount());

        jackpotRepository.save(jackpot);

        log.info(
                "Jackpot won! betId={} userId={} rewardAmount={}",
                betId,
                bet.getUserId(),
                rewardAmount
        );

        return RewardEvaluationResponse.builder()
                .winner(true)
                .rewardAmount(rewardAmount)
                .message("Congratulations! Jackpot won")
                .build();
    }
}