package com.svi.training.tictactoe.dto.request.room;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class JoinRoomRequest {

    @NotNull(message = "Room id is required")
    private UUID roomId;

    @NotNull(message = "Player id is required")
    private UUID guestPlayerId;

}
