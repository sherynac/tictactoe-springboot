package com.svi.training.tictactoe.dto.request.room;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record JoinRoomRequest(
        @NotNull(message = "Player id is required")
        UUID playerId
) {
}
