package com.svi.training.tictactoe.dto.response.game;

import com.svi.training.tictactoe.enums.PlayerSymbol;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ReplayResponse(UUID gameId, List<MoveView> moves) {
    public record MoveView(int moveNumber, UUID playerId, PlayerSymbol symbol, int location, Instant savedAt) {
    }
}
