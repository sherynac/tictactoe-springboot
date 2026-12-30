package com.svi.training.tictactoe.mapper;

import com.svi.training.tictactoe.dto.request.player.CreatePlayerRequest;
import com.svi.training.tictactoe.dto.response.player.CreatePlayerResponse;
import com.svi.training.tictactoe.dto.response.player.PlayerInfoResponse;
import com.svi.training.tictactoe.entity.Player;
import com.svi.training.tictactoe.enums.PlayerStatus;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PlayerMapper {
    public PlayerInfoResponse toInfo(Player player) {
        return new PlayerInfoResponse(player.getPlayerId(), player.getPlayerName());
    }

    public Player toEntity(CreatePlayerRequest request) {
        Player player = new Player();
        player.setPlayerId(UUID.randomUUID());
        player.setPlayerName(request.playerName().trim());
        player.setPlayerStatus(PlayerStatus.AVAILABLE);
        return player;
    }

    public CreatePlayerResponse toResponse(Player player) {
        return new CreatePlayerResponse(player.getPlayerId(), player.getPlayerName());
    }
}
