package com.svi.training.tictactoe.dto.request.room;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class CreateRoomRequest {
    @NotNull(message = "Host player id is required")
    private UUID hostPlayerId;

    public UUID getHostPlayerId() {
        return hostPlayerId;
    }

    public void setHostPlayerId(UUID hostPlayerId) {
        this.hostPlayerId = hostPlayerId;
    }
}
