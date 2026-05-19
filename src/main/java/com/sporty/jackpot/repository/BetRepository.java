package com.sporty.jackpot.repository;

import com.sporty.jackpot.entity.Bet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BetRepository extends JpaRepository<Bet, String> {
}
