package com.svi.training.tictactoe.controller;

import com.svi.training.tictactoe.dto.common.ApiResponse;
import com.svi.training.tictactoe.dto.response.game.GameInfoResponse;
import com.svi.training.tictactoe.dto.response.game.ReplayResponse;
import com.svi.training.tictactoe.dto.response.game.PagedGamesResponse;
import com.svi.training.tictactoe.enums.SuccessMessages;
import com.svi.training.tictactoe.service.HistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class HistoryController {
    private final HistoryService history;

    public HistoryController(HistoryService history) {
        this.history = history;
    }

    @GetMapping("/games")
    public ResponseEntity<ApiResponse<List<GameInfoResponse>>> getGames() {
        return ResponseEntity.ok(new ApiResponse<>(history.getGames(null), SuccessMessages.GAMES_RETRIEVED));
    }

    @GetMapping("/players/{playerId}/games")
    public ResponseEntity<ApiResponse<PagedGamesResponse>> getPlayerGames(@PathVariable UUID playerId,
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(new ApiResponse<>(history.getPlayerGamesPage(playerId, page, size),
                SuccessMessages.GAMES_RETRIEVED));
    }

    @GetMapping("/games/{gameId}")
    public ResponseEntity<ApiResponse<GameInfoResponse>> getGame(@PathVariable UUID gameId) {
        return ResponseEntity.ok(new ApiResponse<>(history.getGame(gameId), SuccessMessages.GAME_RETRIEVED));
    }

    @GetMapping("/games/{gameId}/replay")
    public ResponseEntity<ApiResponse<ReplayResponse>> getReplay(@PathVariable UUID gameId) {
        return ResponseEntity.ok(new ApiResponse<>(history.getReplay(gameId), SuccessMessages.REPLAY_RETRIEVED));
    }
}
