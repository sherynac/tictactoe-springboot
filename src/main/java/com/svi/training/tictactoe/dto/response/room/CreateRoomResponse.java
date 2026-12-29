package com.svi.training.tictactoe.dto.response.room;

import com.svi.training.tictactoe.enums.PlayerSymbol;
import java.util.UUID;

public record CreateRoomResponse(
        UUID roomId,
        String roomKey,
        UUID hostPlayerId,
        PlayerSymbol hostSymbol
) {
}
