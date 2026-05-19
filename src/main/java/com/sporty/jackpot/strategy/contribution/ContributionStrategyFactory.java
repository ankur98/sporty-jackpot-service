package com.sporty.jackpot.strategy.contribution;

import com.sporty.jackpot.enums.ContributionType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ContributionStrategyFactory {

    private final FixedContributionStrategy fixedContributionStrategy;

    private final VariableContributionStrategy variableContributionStrategy;

    public ContributionStrategy getStrategy(
            final ContributionType contributionType
    ) {

        return switch (contributionType) {

            case FIXED -> fixedContributionStrategy;

            case VARIABLE -> variableContributionStrategy;
        };
    }
}