package com.sporty.jackpot.kafka;

import com.sporty.jackpot.constants.KafkaTopics;
import com.sporty.jackpot.dto.BetRequest;
import com.sporty.jackpot.exception.BetAlreadyProcessedException;
import com.sporty.jackpot.exception.JackpotNotFoundException;
import com.sporty.jackpot.service.BetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class JackpotBetConsumer {

    private final BetService betService;

    @KafkaListener(topics = KafkaTopics.JACKPOT_BETS_TOPIC, groupId = "jackpot-group")
    public void consume(final BetRequest request) {

        try {
            betService.processBet(request);
        } catch (BetAlreadyProcessedException e) {
            log.warn(
                    "Skipping duplicate bet — already processed. betId={}",
                    request.getBetId()
            );
        } catch (JackpotNotFoundException e) {
            log.error(
                    "Dropping bet — jackpot not found. betId={} jackpotId={}",
                    request.getBetId(),
                    request.getJackpotId()
            );
        } catch (Exception e) {
            log.error(
                    "Unexpected error processing bet. betId={}",
                    request.getBetId(), e
            );
        }
    }
}