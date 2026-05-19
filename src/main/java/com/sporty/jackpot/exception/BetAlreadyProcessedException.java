package com.sporty.jackpot.exception;

public class BetAlreadyProcessedException extends RuntimeException {

    public BetAlreadyProcessedException(final String message) {
        super(message);
    }
}