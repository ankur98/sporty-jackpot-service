package com.sporty.jackpot.repository;

import com.sporty.jackpot.entity.JackpotContribution;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JackpotContributionRepository
        extends JpaRepository<JackpotContribution, Long> {
}