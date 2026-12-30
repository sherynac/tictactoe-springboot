package com.svi.training.tictactoe.service;

import com.svi.training.tictactoe.dto.request.player.CreatePlayerRequest;
import com.svi.training.tictactoe.dto.response.player.CreatePlayerResponse;
import com.svi.training.tictactoe.dto.response.player.PlayerInfoResponse;
import com.svi.training.tictactoe.dto.response.player.PlayerStatsResponse;

import java.util.List;

public interface PlayerService {
    CreatePlayerResponse createPlayer(CreatePlayerRequest request);
    List<PlayerStatsResponse> getPlayerStats();
    List<PlayerInfoResponse> getPlayers();
}
