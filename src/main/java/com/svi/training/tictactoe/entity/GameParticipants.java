package com.svi.training.tictactoe.entity;

import java.time.Instant;
import java.util.UUID;

public record GameParticipants(UUID gameId, UUID roomId, UUID hostPlayerId, UUID guestPlayerId,
                               Instant createdAt) {
}
