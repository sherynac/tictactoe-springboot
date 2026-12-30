package com.svi.training.tictactoe.dto.response.game;

import com.svi.training.tictactoe.enums.GameStatus;
import com.svi.training.tictactoe.enums.EndReason;
import com.svi.training.tictactoe.enums.PlayerSymbol;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record GameInfoResponse(
        UUID gameId, UUID hostPlayerId, String hostPlayerName,
        UUID guestPlayerId, String guestPlayerName,
        GameStatus status, List<String> board, PlayerSymbol nextSymbol,
        UUID winnerId
) {
}
