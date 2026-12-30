package com.svi.training.tictactoe.service;

import com.svi.training.tictactoe.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe.dto.request.game.EndGameRequest;
import com.svi.training.tictactoe.dto.response.game.ReplayResponse;
import com.svi.training.tictactoe.entity.Game;

import java.util.UUID;

public interface GameService {
    Game startGame(UUID roomId, UUID hostPlayerId, UUID guestPlayerId);
    Game getGame(UUID gameId);
    Game saveMove(UUID gameId, SaveMoveRequest request);
    Game endGame(UUID gameId, EndGameRequest request);
    ReplayResponse getReplay(UUID gameId);
}
