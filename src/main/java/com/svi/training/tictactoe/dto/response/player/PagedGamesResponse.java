package com.svi.training.tictactoe.dto.response.player;

import com.svi.training.tictactoe.dto.response.game.GameSummaryResponse;

import java.util.List;

public record PagedGamesResponse(List<GameSummaryResponse> games, int page, long total) {
}
