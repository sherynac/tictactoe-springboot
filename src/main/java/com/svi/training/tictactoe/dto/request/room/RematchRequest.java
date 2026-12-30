package com.svi.training.tictactoe.dto.request.room;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record RematchRequest(@NotNull(message = "Game is required") UUID gameId,
                             @NotNull(message = "Player is required") UUID playerId) {
}
