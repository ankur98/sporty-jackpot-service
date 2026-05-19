package com.sporty.jackpot.entity;

import jakarta.persistence.Entity;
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
public class Bet {

    @Id
    private String betId;

    private String userId;

    private Long jackpotId;

    private BigDecimal betAmount;

    private LocalDateTime createdAt;
}