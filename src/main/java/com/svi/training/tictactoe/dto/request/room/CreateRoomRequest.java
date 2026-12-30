package com.svi.training.tictactoe.dto.request.room;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateRoomRequest(@NotNull(message = "Host player id is required") UUID hostPlayerId) {
}
