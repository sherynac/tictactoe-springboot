package com.svi.training.tictactoe.dto.request.room;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class RematchRequest {
    @NotNull(message = "Player is required")
    private UUID playerId;

    public UUID getPlayerId() {
        return playerId;
    }

    public void setPlayerId(UUID playerId) {
        this.playerId = playerId;
    }
}
