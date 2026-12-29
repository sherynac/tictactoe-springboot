package com.svi.training.tictactoe.repository;

import com.svi.training.tictactoe.entity.Player;

public interface PlayerRepository {
    void save(Player player);
    boolean existsByName(String name);
}
