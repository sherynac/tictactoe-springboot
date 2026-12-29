package com.svi.training.tictactoe.dto.request.game;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class LeaveGameRequest {
    @NotNull(message = "Player id is required")
    private UUID playerId;
}
