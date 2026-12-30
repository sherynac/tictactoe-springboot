package com.svi.training.tictactoe.dto.response.room;

import com.svi.training.tictactoe.dto.response.game.GameInfoResponse;
import com.svi.training.tictactoe.enums.PlayerSymbol;

import java.util.UUID;

public record JoinRoomResponse(UUID roomId, PlayerSymbol playerSymbol, GameInfoResponse game) {
}
