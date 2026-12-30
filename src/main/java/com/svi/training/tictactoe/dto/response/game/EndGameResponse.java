package com.svi.training.tictactoe.dto.response.game;

import com.svi.training.tictactoe.enums.GameStatus;
import java.time.Instant;
import java.util.UUID;

public record EndGameResponse(UUID gameId, GameStatus status, String result, UUID winnerId, Instant endedAt) {
}
