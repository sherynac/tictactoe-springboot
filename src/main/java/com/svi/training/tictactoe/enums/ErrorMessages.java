package com.svi.training.tictactoe.enums;

public enum ErrorMessages {
    PLAYER_NOT_FOUND("Player not found"),
    PLAYER_HAS_ACTIVE_ROOM("Player already has an active room or game");

    private final String message;

    ErrorMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
