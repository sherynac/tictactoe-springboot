package com.svi.training.tictactoe.service;

import com.svi.training.tictactoe.dto.request.player.CreatePlayerRequest;
import com.svi.training.tictactoe.dto.response.player.CreatePlayerResponse;

public interface PlayerService {
    CreatePlayerResponse createPlayer(CreatePlayerRequest request);

}
