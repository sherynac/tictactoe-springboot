package com.svi.training.tictactoe.enums;

public enum ErrorMessages {
    PLAYER_NOT_FOUND("Player not found"),
    ROOM_NOT_FOUND("Room not found"),
    GAME_NOT_FOUND("Game not found"),

    PLAYER_HAS_ACTIVE_ROOM("Player already has an active room or game"),
    ALREADY_IN_ROOM("Player is already in this room"),
    ROOM_FULL("Room is full"),
    ROOM_NOT_JOINABLE("Room is not waiting"),
    ROOM_IN_GAME("Room is already in game"),
    ROOM_NOT_IN_GAME("Room is not in game"),
    ROOM_CANNOT_LEAVE("Only waiting or finished rooms can be closed"),

    PLAYER_NOT_IN_ROOM("Player is not part of this room"),
    WINNER_NOT_IN_ROOM("Winner is not a room participant"),
    PLAYER_NOT_IN_GAME("Player is not part of this game"),
    NOT_PLAYERS_TURN("It is not this player's turn"),
    CELL_ALREADY_TAKEN("Cell is already taken"),
    INVALID_LOCATION("Location must be between 0 and 8"),
    SYMBOL_MISMATCH("Symbol does not match this player"),
    GAME_ALREADY_ENDED("Game has already ended"),
    REMATCH_REQUIRES_FINISHED("Rematch requires the latest finished game"),
    REMATCH_REQUIRES_PLAYERS("Rematch requires two players and a finished game"),
    PLAYER_NAME_EXISTS("Player name already exists: %s"),
    VALIDATION_FAILED("Validation failed"),
    MALFORMED_BODY("Malformed request body"),
    UNSUPPORTED_MEDIA_TYPE("Unsupported media type"),
    METHOD_NOT_ALLOWED("Method not allowed"),
    ENDPOINT_NOT_FOUND("Endpoint not found"),
    UNEXPECTED_ERROR("Unexpected error"),
    INVALID_PAGINATION("Page must be positive"),

    INVALID_PARAMETER("Invalid value '%s' for parameter '%s'"),
    MISSING_PARAMETER("Missing required parameter '%s'");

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
