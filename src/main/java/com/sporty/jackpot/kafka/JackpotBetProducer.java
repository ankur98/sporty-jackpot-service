package com.sporty.jackpot.kafka;

import com.sporty.jackpot.constants.KafkaTopics;
import com.sporty.jackpot.dto.BetRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class JackpotBetProducer {

    private final KafkaTemplate<String, BetRequest> kafkaTemplate;

    public void publish(final BetRequest request) {

        kafkaTemplate
                .send(KafkaTopics.JACKPOT_BETS_TOPIC, request.getJackpotId().toString(), request)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error(
                                "Failed to publish bet to Kafka. betId={} jackpotId={}",
                                request.getBetId(),
                                request.getJackpotId(),
                                ex
                        );
                    } else {
                        log.info(
                                "Bet published successfully. betId={} jackpotId={} offset={}",
                                request.getBetId(),
                                request.getJackpotId(),
                                result.getRecordMetadata().offset()
                        );
                    }
                });
    }
}