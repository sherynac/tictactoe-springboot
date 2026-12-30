package com.svi.training.tictactoe.dto.response.room;

import com.svi.training.tictactoe.enums.RoomStatus;
import java.util.List;
import java.util.UUID;

public record LobbyRoomsResponse(List<RoomSummary> rooms) {
    public record RoomSummary(UUID roomId, String roomKey, UUID hostPlayerId, RoomStatus status) {
    }
}
