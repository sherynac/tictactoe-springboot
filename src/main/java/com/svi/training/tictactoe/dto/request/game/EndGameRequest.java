package com.svi.training.tictactoe.dto.request.game;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record EndGameRequest(@NotNull(message = "Game id is required") UUID gameId,
                             @NotNull(message = "Player id is required") UUID playerId) {
}
