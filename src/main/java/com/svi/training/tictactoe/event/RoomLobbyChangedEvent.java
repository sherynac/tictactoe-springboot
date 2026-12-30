package com.svi.training.tictactoe.event;

import com.svi.training.tictactoe.dto.response.room.LobbyRoomsResponse;

public record RoomLobbyChangedEvent(LobbyRoomsResponse lobby) {
}
