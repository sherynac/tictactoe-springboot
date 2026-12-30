package com.svi.training.tictactoe.dto.response.room;

import com.svi.training.tictactoe.dto.response.game.GameInfoResponse;
import java.util.UUID;

public record RematchResponse(boolean started, UUID requestedBy, GameInfoResponse game) {
}
