package com.svi.training.tictactoe.repository;

import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.entity.Move;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GameRepository {
    void save(Game game);
    Optional<Game> findById(UUID gameId);
    List<Game> findAll();
    List<Game> findByRoomId(UUID roomId);
    void saveMove(Move move);
    List<Move> findMovesByGameId(UUID gameId);
}