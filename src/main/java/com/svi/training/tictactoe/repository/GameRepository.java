package com.svi.training.tictactoe.repository;

import com.svi.training.tictactoe.entity.Move;

import java.util.List;
import java.util.UUID;

public interface GameRepository {
    void create(UUID gameId);
    void append(Move move);
    List<Move> findByGameId(UUID gameId);
}
