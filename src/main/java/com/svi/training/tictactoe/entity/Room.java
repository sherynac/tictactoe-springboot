package com.svi.training.tictactoe.entity;

import com.svi.training.tictactoe.enums.RoomStatus;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class Room {
    private UUID roomId;
    private String roomKey;
    private RoomStatus roomStatus;
    private UUID hostPlayerId;
    private UUID guestPlayerId;
    private UUID currentGameId;
    private UUID rematchRequestedBy;
    private Instant createdAt;
}
