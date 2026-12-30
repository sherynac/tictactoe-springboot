package com.svi.training.tictactoe.repository;

import com.svi.training.tictactoe.entity.Room;
import java.util.Optional;
import java.util.List;
import java.util.UUID;

public interface RoomRepository {
    void save(Room room);
    Optional<Room> findActiveByPlayerId(UUID playerId);
    Optional<Room> findById(UUID roomId);
    Optional<Room> findByRoomKey(String roomKey);
    List<Room> findAll();
    boolean existsByRoomKey(String roomKey);
}
