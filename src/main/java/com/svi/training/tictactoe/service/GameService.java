package com.svi.training.tictactoe.service;

import com.svi.training.tictactoe.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.entity.Room;

import java.util.UUID;

public interface GameService {
    Game startGame(Room room);
    Game getGame(UUID gameId);
    Game saveMove(UUID gameId, SaveMoveRequest request);
}
