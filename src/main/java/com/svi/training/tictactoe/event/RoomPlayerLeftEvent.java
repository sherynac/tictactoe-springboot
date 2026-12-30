package com.svi.training.tictactoe.event;

import java.util.UUID;

public record RoomPlayerLeftEvent(UUID roomId, UUID playerId){
}
