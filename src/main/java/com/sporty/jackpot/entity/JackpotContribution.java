package com.sporty.jackpot.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JackpotContribution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     * Original bet reference
     */
    private String betId;

    private String userId;

    private Long jackpotId;

    /*
     * Actual bet amount
     */
    private BigDecimal stakeAmount;

    /*
     * Amount contributed into jackpot
     */
    private BigDecimal contributionAmount;

    /*
     * Jackpot pool after contribution
     */
    private BigDecimal currentJackpotAmount;

    private LocalDateTime createdAt;
}