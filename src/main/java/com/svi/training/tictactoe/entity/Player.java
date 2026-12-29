package com.svi.training.tictactoe.entity;

import com.svi.training.tictactoe.enums.PlayerStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class Player {
    private UUID playerId;
    private String playerName;
    private PlayerStatus playerStatus;
}
