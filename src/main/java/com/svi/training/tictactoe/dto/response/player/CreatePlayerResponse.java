package com.svi.training.tictactoe.dto.response.player;

import java.util.UUID;

public record CreatePlayerResponse(
        UUID playerId,
        String playerName
) {
}
