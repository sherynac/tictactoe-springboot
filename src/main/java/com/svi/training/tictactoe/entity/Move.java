package com.svi.training.tictactoe.entity;

import com.svi.training.tictactoe.enums.PlayerSymbol;

import java.time.Instant;
import java.util.UUID;

public class Move {
    private UUID gameId;
    private UUID playerId;
    private PlayerSymbol symbol;
    private int location;
    private Instant dateSave;

    public Move(UUID gameId, UUID playerId, PlayerSymbol symbol,
                Integer location, Instant dateSave) {
        this.gameId = gameId;
        this.playerId = playerId;
        this.symbol = symbol;
        this.location = location;
        this.dateSave = dateSave;
    }

    public UUID getGameId() {
        return gameId;
    }

    public void setGameId(UUID gameId) {
        this.gameId = gameId;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public void setPlayerId(UUID playerId) {
        this.playerId = playerId;
    }

    public PlayerSymbol getSymbol() {
        return symbol;
    }

    public void setSymbol(PlayerSymbol symbol) {
        this.symbol = symbol;
    }

    public Integer getLocation() {
        return location;
    }

    public void setLocation(Integer location) {
        this.location = location;
    }

    public Instant getDateSave() {
        return dateSave;
    }

    public void setDateSave(Instant dateSave) {
        this.dateSave = dateSave;
    }
}
