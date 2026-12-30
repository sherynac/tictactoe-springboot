package com.svi.training.tictactoe.repository;

import com.svi.training.tictactoe.entity.Game;
import java.util.Optional;
import java.util.UUID;

public interface GameRepository {
    void save(Game game);
    Optional<Game> findById(UUID gameId);
}
