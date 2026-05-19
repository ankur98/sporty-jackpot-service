package com.sporty.jackpot.exception;

public class JackpotNotFoundException extends RuntimeException {

    public JackpotNotFoundException(final String message) {
        super(message);
    }
}