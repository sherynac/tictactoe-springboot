package com.svi.training.tictactoe.enums;

public enum SuccessMessages {
    PLAYER_CREATED( "Player created successfully!"),
    ROOM_CREATED("Room created successfully!"),
    JOIN_SUCCESS("Player has joined successfully!"),
    WATCH_SUCCESS("Room retrieved successfully!"),
    MOVE_SAVED("Move saved successfully!"),
    GAME_ENDED("Game ended successfully!"),
    REMATCH_UPDATED("Rematch updated successfully!"),
    SCORE_RETRIEVED("Score retrieved successfully!"),
    LOBBY_RETRIEVED("Lobby rooms retrieved successfully!"),
    ROOM_LEFT("Room closed successfully!"),
    PLAYERS_RETRIEVED("Players retrieved successfully!"),
    PLAYER_RETRIEVED("Player retrieved successfully!"),
    GAMES_RETRIEVED("Games retrieved successfully!"),
    GAME_RETRIEVED("Game retrieved successfully!"),
    REPLAY_RETRIEVED("Replay retrieved successfully!");

    private final String message;

    SuccessMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
