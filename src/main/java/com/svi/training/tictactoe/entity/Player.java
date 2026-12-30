package com.svi.training.tictactoe.entity;

import com.svi.training.tictactoe.enums.PlayerStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.UUID;
import java.util.List;

@Getter
@Setter
public class Player {
    private UUID playerId;
    private String playerName;
    private PlayerStatus playerStatus;
    private UUID currentRoomId;
    private List<UUID> gameIds = new ArrayList<>();
}
