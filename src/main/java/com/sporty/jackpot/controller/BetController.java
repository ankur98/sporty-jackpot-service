package com.sporty.jackpot.controller;

import com.sporty.jackpot.dto.BetRequest;
import com.sporty.jackpot.service.BetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/bets")
@RequiredArgsConstructor
public class BetController {

    private final BetService betService;

    @PostMapping
    public ResponseEntity<String> createBet(@Valid @RequestBody BetRequest request) {

        betService.publishBet(request);

        return ResponseEntity.ok("Bet published to Kafka successfully");
    }
}
