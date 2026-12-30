package com.svi.training.tictactoe.repository;

import com.svi.training.tictactoe.entity.Player;
import java.util.Optional;
import java.util.List;
import java.util.UUID;

public interface PlayerRepository {
    void save(Player player);
    boolean existsByName(String name);
    Optional<Player> findById(UUID playerId);
    List<Player> findAll();
}
