package com.svi.training.tictactoe.repository;

import com.svi.training.tictactoe.entity.RoomScore;
import java.util.Optional;
import java.util.UUID;

public interface RoomScoreRepository {
    void save(RoomScore score);
    Optional<RoomScore> findByRoomId(UUID roomId);
}
