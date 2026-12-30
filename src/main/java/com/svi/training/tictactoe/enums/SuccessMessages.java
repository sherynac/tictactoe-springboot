package com.svi.training.tictactoe.enums;

public enum SuccessMessages {
    PLAYER_CREATED( "Player created successfully!"),
    ROOM_CREATED("Room created successfully!"),
    GAME_STARTED("Game has started successfully!"),
    JOIN_SUCCESS("Player has joined successfully!"),
    WATCH_SUCCESS("Room retrieved successfully!"),
    MOVE_SAVED("Move saved successfully!");

    private final String message;

    SuccessMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
