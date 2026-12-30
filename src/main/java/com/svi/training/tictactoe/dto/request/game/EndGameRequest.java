package com.svi.training.tictactoe.dto.request.game;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record EndGameRequest(@NotNull(message = "Player id is required") UUID playerId) {
}
