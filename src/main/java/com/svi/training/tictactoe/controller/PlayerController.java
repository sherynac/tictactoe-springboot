package com.svi.training.tictactoe.controller;

import com.svi.training.tictactoe.dto.request.player.CreatePlayerRequest;
import com.svi.training.tictactoe.dto.response.player.CreatePlayerResponse;
import com.svi.training.tictactoe.dto.response.player.PagedGamesResponse;
import com.svi.training.tictactoe.dto.response.player.PlayerStatsResponse;
import com.svi.training.tictactoe.service.PlayerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api/v1/players")
public class PlayerController {
    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @PostMapping
    public ResponseEntity<CreatePlayerResponse> createPlayer(@Valid @RequestBody CreatePlayerRequest request) {
        CreatePlayerResponse response = playerService.createPlayer(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<PlayerStatsResponse>> getPlayers() {
        List<PlayerStatsResponse> responses = playerService.getPlayerStats();
        return ResponseEntity.status(HttpStatus.OK)
                .body(responses);
    }

    @GetMapping("/{playerId}/games")
    public ResponseEntity<PagedGamesResponse> getPlayerGames(@Valid @PathVariable UUID playerId,
                                                                   @RequestParam(defaultValue = "1") int page) {
        PagedGamesResponse responses = playerService.getPlayerGames(playerId, page);
        return ResponseEntity.status(HttpStatus.OK)
                .body(responses);
    }

}
