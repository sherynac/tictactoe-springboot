package com.svi.training.tictactoe.dto.request.room;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class LeaveRoomRequest {
    @NotNull(message = "Player id is required")
    private UUID playerId;

    public UUID getPlayerId() {
        return playerId;
    }

    public void setPlayerId(UUID playerId) {
        this.playerId = playerId;
    }
}
