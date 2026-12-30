package com.svi.training.tictactoe.controller;

import com.svi.training.tictactoe.dto.common.ApiResponse;
import com.svi.training.tictactoe.dto.request.player.CreatePlayerRequest;
import com.svi.training.tictactoe.dto.response.player.CreatePlayerResponse;
import com.svi.training.tictactoe.dto.response.player.PlayerInfoResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;
import java.util.UUID;
import com.svi.training.tictactoe.enums.SuccessMessages;
import com.svi.training.tictactoe.service.PlayerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/v1/players")
public class PlayerController {
    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PlayerInfoResponse>>> getPlayers() {
        return ResponseEntity.ok(new ApiResponse<>(playerService.getPlayers(), SuccessMessages.PLAYERS_RETRIEVED));
    }

    @GetMapping("/{playerId}")
    public ResponseEntity<ApiResponse<PlayerInfoResponse>> getPlayer(@PathVariable UUID playerId) {
        return ResponseEntity.ok(new ApiResponse<>(playerService.getPlayer(playerId), SuccessMessages.PLAYER_RETRIEVED));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CreatePlayerResponse>> createPlayer(@Valid @RequestBody CreatePlayerRequest request) {
        CreatePlayerResponse response = playerService.createPlayer(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(response, SuccessMessages.PLAYER_CREATED));
    }


}
