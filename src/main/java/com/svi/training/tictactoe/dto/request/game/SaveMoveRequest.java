package com.svi.training.tictactoe.dto.request.game;

import com.svi.training.tictactoe.enums.PlayerSymbol;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SaveMoveRequest(
        @NotNull(message = "Game id is required")
        UUID gameId,

        @NotNull(message = "Player id is required")
        UUID playerId,

        @NotNull(message = "Symbol is required")
        PlayerSymbol symbol,

        @NotNull(message = "Location is required")
        @Min(0) @Max(8)
        Integer location
) {
}
