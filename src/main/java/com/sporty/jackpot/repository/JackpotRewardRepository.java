package com.sporty.jackpot.repository;

import com.sporty.jackpot.entity.JackpotReward;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JackpotRewardRepository extends JpaRepository<JackpotReward, Long> {
    boolean existsByBetId(String betId);
}