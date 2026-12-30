package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.response.room.GetScoreResponse;
import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.entity.Room;
import com.svi.training.tictactoe.enums.ErrorMessages;
import com.svi.training.tictactoe.enums.GameStatus;
import com.svi.training.tictactoe.repository.RoomRepository;
import com.svi.training.tictactoe.service.GameService;
import com.svi.training.tictactoe.service.LifecycleLock;
import com.svi.training.tictactoe.service.ScoreService;
import com.svi.training.tictactoe.util.EntityUtil;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ScoreServiceImpl implements ScoreService {
    private final RoomRepository rooms;
    private final GameService games;
    private final LifecycleLock lock;

    public ScoreServiceImpl(RoomRepository rooms, GameService games, LifecycleLock lock) {
        this.rooms = rooms;
        this.games = games;
        this.lock = lock;
    }

    @Override
    public GetScoreResponse getScore(UUID roomId) {
        synchronized (lock) {
            return calculateScore(roomId);
        }
    }

    private GetScoreResponse calculateScore(UUID roomId) {
        Room room = EntityUtil.getOrThrow(rooms.findById(roomId), ErrorMessages.ROOM_NOT_FOUND.getMessage());
        int hostWins = 0, guestWins = 0, draws = 0;
        for (UUID id : room.getGameIds()) {
            Game game = games.getGame(id);
            if (game.getGameStatus() != GameStatus.COMPLETED && game.getGameStatus() != GameStatus.ABANDONED) {
                continue;
            }
            if (game.getWinnerId() == null) {
                draws++;
            } else if (game.getWinnerId().equals(room.getHostPlayerId())) {
                hostWins++;
            } else if (game.getWinnerId().equals(room.getGuestPlayerId())) {
                guestWins++;
            } else {
                throw new IllegalStateException(ErrorMessages.WINNER_NOT_IN_ROOM.getMessage());
            }
        }
        return new GetScoreResponse(hostWins, guestWins, draws);
    }
}
