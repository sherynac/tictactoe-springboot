package com.svi.training.tictactoe.entity;

import com.svi.training.tictactoe.enums.GameStatus;

import java.util.UUID;

public class Game {
    private UUID gameId;
    private UUID roomId;
    private UUID hostPlayerId;
    private UUID guestPlayerId;
    private GameStatus gameStatus;

}
