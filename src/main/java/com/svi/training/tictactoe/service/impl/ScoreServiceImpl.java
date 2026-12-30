package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.response.room.GetScoreResponse;
import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.entity.Room;
import com.svi.training.tictactoe.entity.RoomScore;
import com.svi.training.tictactoe.enums.ErrorMessages;
import com.svi.training.tictactoe.enums.GameStatus;
import com.svi.training.tictactoe.repository.GameRepository;
import com.svi.training.tictactoe.repository.RoomRepository;
import com.svi.training.tictactoe.repository.RoomScoreRepository;
import com.svi.training.tictactoe.service.LifecycleLock;
import com.svi.training.tictactoe.service.ScoreService;
import com.svi.training.tictactoe.util.EntityUtil;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ScoreServiceImpl implements ScoreService {
    private final RoomRepository rooms;
    private final GameRepository games;
    private final RoomScoreRepository scores;
    private final LifecycleLock lock;

    public ScoreServiceImpl(RoomRepository rooms, GameRepository games, RoomScoreRepository scores, LifecycleLock lock) {
        this.rooms = rooms;
        this.games = games;
        this.scores = scores;
        this.lock = lock;
    }

    @Override
    public GetScoreResponse getScore(UUID roomId) {
        synchronized (lock) {
            RoomScore score = calculate(roomId);
            return new GetScoreResponse(score.getHostWins(), score.getGuestWins(), score.getDraws());
        }
    }

    @Override
    public void updateScore(UUID roomId) {
        synchronized (lock) {
            scores.save(calculate(roomId));
        }
    }

    private RoomScore calculate(UUID roomId) {
        Room room = EntityUtil.getOrThrow(rooms.findById(roomId),
                ErrorMessages.ROOM_NOT_FOUND.getMessage());
        RoomScore score = new RoomScore();
        score.setRoomId(roomId);

        for (Game game : games.findByRoomId(roomId)) {
            if (game.getGameStatus() != GameStatus.IN_PROGRESS) {
                addResult(score, room, game.getWinnerId());
            }
        }
        return score;
    }

    private void addResult(RoomScore score, Room room, UUID winnerId) {
        if (winnerId == null) {
            score.setDraws(score.getDraws() + 1);
        } else if (winnerId.equals(room.getHostPlayerId())) {
            score.setHostWins(score.getHostWins() + 1);
        } else if (winnerId.equals(room.getGuestPlayerId())) {
            score.setGuestWins(score.getGuestWins() + 1);
        } else {
            throw new IllegalStateException(ErrorMessages.WINNER_NOT_IN_ROOM.getMessage());
        }
    }
}
