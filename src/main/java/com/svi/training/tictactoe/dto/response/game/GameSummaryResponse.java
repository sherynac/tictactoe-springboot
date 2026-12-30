package com.svi.training.tictactoe.dto.response.game;

import com.svi.training.tictactoe.enums.GameStatus;

import java.time.Instant;
import java.util.UUID;

public record GameSummaryResponse(
        UUID gameId,
        UUID hostPlayerId, String hostPlayerName,
        UUID guestPlayerId, String guestPlayerName,
        GameStatus status, UUID winnerId, Instant createdAt
) {
}