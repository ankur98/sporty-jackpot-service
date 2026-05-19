package com.sporty.jackpot.entity;

import com.sporty.jackpot.enums.ContributionType;
import com.sporty.jackpot.enums.RewardType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Jackpot {

    @Id
    private Long id;

    private String name;

    private BigDecimal poolAmount;

    private BigDecimal initialPoolAmount;

    /*
     * Contribution Configuration
     */
    private Double fixedContributionPercentage;

    private Double baseContributionPercentage;

    private Double minimumContributionPercentage;

    private Double contributionDecreaseRate;

    /*
     * Reward Configuration
     */
    private Double fixedRewardChancePercentage;

    private Double baseRewardChancePercentage;

    private Double rewardIncreaseRate;

    private BigDecimal rewardMaxPoolThreshold;

    @Enumerated(EnumType.STRING)
    private ContributionType contributionType;

    @Enumerated(EnumType.STRING)
    private RewardType rewardType;

    /*
     * Optimistic Locking
     */
    @Version
    private Long version;
}