package com.svi.training.tictactoe.entity;

import com.svi.training.tictactoe.enums.GameStatus;
import com.svi.training.tictactoe.enums.PlayerSymbol;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class Game {
    private UUID gameId;
    private UUID roomId;
    private UUID hostPlayerId;
    private String hostPlayerName;
    private UUID guestPlayerId;
    private String guestPlayerName;
    private GameStatus gameStatus;
    private String board;
    private PlayerSymbol nextSymbol;
    private UUID winnerId;
    private Instant createdAt;
    private Instant endedAt;

}
