package com.svi.training.tictactoe.entity;

import com.svi.training.tictactoe.enums.RoomStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class Room {
    private UUID roomId;
    private String roomKey;
    private RoomStatus roomStatus;
    private UUID hostPlayerId;
    private UUID guestPlayerId;
    private Instant createdAt;
    private UUID rematchRequestedBy;
    private List<UUID> gameIds = new ArrayList<>();

    public UUID getCurrentGameId() {
        return gameIds.isEmpty() ? null : gameIds.get(gameIds.size() - 1);
    }

    public void addGameId(UUID gameId) {
        gameIds.add(gameId);
    }
}
