package com.svi.training.tictactoe.service;

import com.svi.training.tictactoe.dto.request.player.CreatePlayerRequest;
import com.svi.training.tictactoe.dto.response.player.CreatePlayerResponse;
import com.svi.training.tictactoe.dto.response.player.PagedGamesResponse;
import com.svi.training.tictactoe.dto.response.player.PlayerStatsResponse;

import java.util.List;
import java.util.UUID;

public interface PlayerService {
    CreatePlayerResponse createPlayer(CreatePlayerRequest request);
    List<PlayerStatsResponse> getPlayerStats();
    PagedGamesResponse getPlayerGames(UUID playerId, int page);
}
