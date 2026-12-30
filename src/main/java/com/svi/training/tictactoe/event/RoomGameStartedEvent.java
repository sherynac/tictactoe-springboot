package com.svi.training.tictactoe.event;

import com.svi.training.tictactoe.dto.response.game.GameInfoResponse;

import java.util.UUID;

public record RoomGameStartedEvent(UUID roomId, GameInfoResponse game) {
}
