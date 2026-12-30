package com.svi.training.tictactoe.repository;

import com.svi.training.tictactoe.entity.Move;
import com.svi.training.tictactoe.entity.GameTermination;
import com.svi.training.tictactoe.entity.GameParticipants;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GameRepository {
    void create(GameParticipants participants);
    void saveParticipants(GameParticipants participants);
    Optional<GameParticipants> findParticipants(UUID gameId);
    void append(Move move);
    List<Move> findByGameId(UUID gameId);
    void saveTermination(GameTermination termination);
    Optional<GameTermination> findTerminationByGameId(UUID gameId);
}
