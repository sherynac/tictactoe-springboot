package com.svi.training.tictactoe.dto.response.player;

import java.util.UUID;

public record PlayerInfoResponse(UUID playerId, String playerName) {
}
