package com.svi.training.tictactoe.entity;

import com.svi.training.tictactoe.enums.PlayerSymbol;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class Move {
    private UUID gameId;
    private UUID playerId;
    private PlayerSymbol symbol;
    private int location;
    private Instant dateSave;
}
