package com.sporty.jackpot.exception;

public class BetNotFoundException extends RuntimeException {

    public BetNotFoundException(final String message) {
        super(message);
    }
}
