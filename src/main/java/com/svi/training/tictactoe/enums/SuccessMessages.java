package com.svi.training.tictactoe.enums;

public enum SuccessMessages {
    PLAYER_CREATED( "Player created successfully!");

    private final String message;

    SuccessMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}