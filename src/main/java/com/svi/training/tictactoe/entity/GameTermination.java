package com.svi.training.tictactoe.entity;

import java.time.Instant;
import java.util.UUID;

public record GameTermination(UUID gameId, UUID playerId, UUID winnerId, Instant endedAt) {
}
