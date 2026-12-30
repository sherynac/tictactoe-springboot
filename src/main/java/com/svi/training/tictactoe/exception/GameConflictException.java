package com.svi.training.tictactoe.exception;

public class GameConflictException extends RuntimeException {
    public GameConflictException(String message) {
        super(message);
    }
}
