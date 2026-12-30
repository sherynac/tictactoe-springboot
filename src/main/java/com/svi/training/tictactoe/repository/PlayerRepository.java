package com.svi.training.tictactoe.repository;

import com.svi.training.tictactoe.entity.Player;
import com.svi.training.tictactoe.enums.PlayerStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlayerRepository {
    void save(Player player);
    boolean existsByName(String name);
    Optional<Player> findById(UUID playerId);
    List<Player> findAll();

    default List<UUID> findGameIds(UUID playerId) {
        return findById(playerId).map(Player::getGameIds).orElseGet(List::of);
    }

    default void addGame(UUID playerId, UUID gameId) {
        Player player = findById(playerId).orElseThrow();
        if (!player.getGameIds().contains(gameId)) {
            player.getGameIds().add(gameId);
            save(player);
        }
    }

    default void updateRoom(UUID playerId, UUID roomId, PlayerStatus status) {
        findById(playerId).ifPresent(player -> {
            player.setCurrentRoomId(roomId);
            player.setPlayerStatus(status);
            save(player);
        });
    }
}
