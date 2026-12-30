package com.svi.training.tictactoe.dto.response.room;

import com.svi.training.tictactoe.enums.RoomStatus;
import java.util.UUID;

public record LeaveRoomResponse(UUID roomId, RoomStatus status) {
}
