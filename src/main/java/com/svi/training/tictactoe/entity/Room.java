package com.svi.training.tictactoe.entity;

import lombok.Getter;
import lombok.Setter;
import com.svi.training.tictactoe.enums.PlayerSymbol;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class Room {
    private UUID roomId;
    private String roomKey;
    private UUID currentGameId;
    private String roomStatus;
    private UUID hostPlayerId;
    private UUID guestPlayerId;
    private int playerCount;
    private Instant createdAt;
    private Instant updatedAt;
}
