package com.svi.training.tictactoe.dto.response.player;

import java.util.UUID;

public record PlayerStatsResponse(UUID playerId, String playerName, int games, int wins) {
}