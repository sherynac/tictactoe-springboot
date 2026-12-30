package com.svi.training.tictactoe.enums;

// Centralized runtime error messages (PPT 6.5 / reference project): services throw
// with these instead of duplicated string literals. Validation messages stay inline in DTOs.
public enum ErrorMessages {
    // --- Not found ---
    PLAYER_NOT_FOUND("Player not found"),
    ROOM_NOT_FOUND("Room not found"),
    GAME_NOT_FOUND("Game not found"),

    // --- Room rules ---
    PLAYER_HAS_ACTIVE_ROOM("Player already has an active room or game"),
    ALREADY_IN_ROOM("Player is already in this room"),
    ROOM_FULL("Room is full"),
    ROOM_NOT_JOINABLE("Room is not waiting"),
    ROOM_IN_GAME("Room is already in game"),
    ROOM_NOT_IN_GAME("Room is not in game"),

    // --- Request handling (GlobalExceptionHandler) ---
    INVALID_PARAMETER("Invalid value '%s' for parameter '%s'");

    private final String message;

    ErrorMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public String format(Object... args) {
        return String.format(message, args);
    }
}
