package com.svi.training.tictactoe.entity;

import com.svi.training.tictactoe.enums.PlayerStatus;

import java.util.UUID;

public class Player {
    private UUID playerId;
    private String playerName;
    private PlayerStatus playerStatus;

    public UUID getPlayerId() {
        return playerId;
    }

    public void setPlayerId(UUID playerId) {
        this.playerId = playerId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public PlayerStatus getPlayerStatus() {
        return playerStatus;
    }

    public void setPlayerStatus(PlayerStatus playerStatus) {
        this.playerStatus = playerStatus;
    }
}
