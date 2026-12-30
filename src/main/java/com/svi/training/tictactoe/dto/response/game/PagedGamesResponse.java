package com.svi.training.tictactoe.dto.response.game;

import java.util.List;

public record PagedGamesResponse(List<GameInfoResponse> games, int page, int size, long total) {
}
