package com.svi.training.tictactoe.event;

import java.util.UUID;

public record GameMoveRejectedEvent(UUID roomId, UUID playerId, String message) {
}
