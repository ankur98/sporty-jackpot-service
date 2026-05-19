package com.sporty.jackpot.service;

import com.sporty.jackpot.dto.BetRequest;
import com.sporty.jackpot.entity.Bet;
import com.sporty.jackpot.entity.Jackpot;
import com.sporty.jackpot.entity.JackpotContribution;
import com.sporty.jackpot.exception.BetAlreadyProcessedException;
import com.sporty.jackpot.exception.JackpotNotFoundException;
import com.sporty.jackpot.kafka.JackpotBetProducer;
import com.sporty.jackpot.repository.BetRepository;
import com.sporty.jackpot.repository.JackpotContributionRepository;
import com.sporty.jackpot.repository.JackpotRepository;
import com.sporty.jackpot.strategy.contribution.ContributionStrategy;
import com.sporty.jackpot.strategy.contribution.ContributionStrategyFactory;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class BetService {

    private final BetRepository betRepository;

    private final JackpotRepository jackpotRepository;

    private final JackpotContributionRepository jackpotContributionRepository;

    private final ContributionStrategyFactory contributionStrategyFactory;

    private final JackpotBetProducer jackpotBetProducer;

    /**
     * Publishes a bet to the Kafka jackpot-bets topic.
     * Called by the REST controller.
     */
    public void publishBet(final BetRequest request) {

        log.info(
                "Publishing bet to Kafka. betId={} jackpotId={}",
                request.getBetId(),
                request.getJackpotId()
        );

        jackpotBetProducer.publish(request);
    }

    /**
     * Processes a bet consumed from the Kafka jackpot-bets topic.
     * Calculates contribution and updates the jackpot pool atomically.
     */
    @Transactional
    public void processBet(final BetRequest request) {

        log.info(
                "Processing betId={} for jackpotId={}",
                request.getBetId(),
                request.getJackpotId()
        );

        /*
         * Idempotency protection
         */
        if (betRepository.existsById(request.getBetId())) {

            log.warn("Duplicate bet detected. betId={}", request.getBetId());

            throw new BetAlreadyProcessedException(
                    "Bet already processed: " + request.getBetId()
            );
        }

        final Jackpot jackpot = jackpotRepository
                .findById(request.getJackpotId())
                .orElseThrow(() -> new JackpotNotFoundException(
                        "Jackpot not found for id: " + request.getJackpotId()
                ));

        final Bet bet = Bet.builder()
                .betId(request.getBetId())
                .userId(request.getUserId())
                .jackpotId(request.getJackpotId())
                .betAmount(request.getBetAmount())
                .createdAt(LocalDateTime.now())
                .build();

        betRepository.save(bet);

        /*
         * Resolve contribution strategy dynamically based on jackpot config
         */
        final ContributionStrategy strategy =
                contributionStrategyFactory.getStrategy(jackpot.getContributionType());

        final BigDecimal contributionAmount = strategy.calculate(bet, jackpot);

        /*
         * Update jackpot pool — protected by @Version for optimistic locking
         */
        final BigDecimal updatedPoolAmount = jackpot.getPoolAmount().add(contributionAmount);

        jackpot.setPoolAmount(updatedPoolAmount);

        jackpotRepository.save(jackpot);

        /*
         * Persist contribution audit log
         */
        final JackpotContribution jackpotContribution =
                JackpotContribution.builder()
                        .betId(bet.getBetId())
                        .userId(bet.getUserId())
                        .jackpotId(jackpot.getId())
                        .stakeAmount(bet.getBetAmount())
                        .contributionAmount(contributionAmount)
                        .currentJackpotAmount(updatedPoolAmount)
                        .createdAt(LocalDateTime.now())
                        .build();

        jackpotContributionRepository.save(jackpotContribution);

        log.info(
                "Bet processed successfully. betId={} contribution={} updatedPool={}",
                bet.getBetId(),
                contributionAmount,
                updatedPoolAmount
        );
    }
}