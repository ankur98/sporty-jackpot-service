package com.sporty.jackpot.controller;

import com.sporty.jackpot.dto.RewardEvaluationRequest;
import com.sporty.jackpot.dto.RewardEvaluationResponse;
import com.sporty.jackpot.service.RewardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/rewards")
@RequiredArgsConstructor
public class RewardController {

    private final RewardService rewardService;

    @PostMapping("/evaluate")
    public ResponseEntity<RewardEvaluationResponse> evaluateReward(
            @Valid @RequestBody final RewardEvaluationRequest request
    ) {

        return ResponseEntity.ok(
                rewardService.evaluateReward(
                        request.getBetId()
                )
        );
    }
}