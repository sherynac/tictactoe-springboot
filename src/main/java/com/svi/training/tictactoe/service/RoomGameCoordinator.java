package com.svi.training.tictactoe.service;

import com.svi.training.tictactoe.dto.request.game.EndGameRequest;
import com.svi.training.tictactoe.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe.dto.request.room.RematchRequest;
import com.svi.training.tictactoe.dto.response.game.EndGameResponse;
import com.svi.training.tictactoe.dto.response.game.GameInfoResponse;
import com.svi.training.tictactoe.dto.response.room.RematchResponse;
import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.entity.Room;
import java.util.UUID;

public interface RoomGameCoordinator {
    Game startJoinedGame(Room room);
    GameInfoResponse saveMove(UUID gameId, SaveMoveRequest request);
    EndGameResponse endGame(UUID gameId, EndGameRequest request);
    RematchResponse rematch(UUID roomId, RematchRequest request);
}
