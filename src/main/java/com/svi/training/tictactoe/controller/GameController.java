package com.svi.training.tictactoe.controller;

import com.svi.training.tictactoe.dto.common.ApiResponse;
import com.svi.training.tictactoe.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe.dto.request.game.EndGameRequest;
import com.svi.training.tictactoe.dto.response.game.EndGameResponse;
import com.svi.training.tictactoe.dto.response.game.GameInfoResponse;
import com.svi.training.tictactoe.enums.SuccessMessages;
import com.svi.training.tictactoe.service.RoomGameCoordinator;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/games")
public class GameController {

    private final RoomGameCoordinator coordinator;

    public GameController(RoomGameCoordinator coordinator) {
        this.coordinator = coordinator;
    }

    @PostMapping("/{gameId}/end")
    public ResponseEntity<ApiResponse<EndGameResponse>> endGame(@PathVariable UUID gameId,
                                                                @Valid @RequestBody EndGameRequest request) {
        return ResponseEntity.ok(new ApiResponse<>(coordinator.endGame(gameId, request), SuccessMessages.GAME_ENDED));
    }

    @PostMapping("/{gameId}/moves")
    public ResponseEntity<ApiResponse<GameInfoResponse>> saveMove(@PathVariable UUID gameId,
                                                                    @Valid @RequestBody SaveMoveRequest request) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(coordinator.saveMove(gameId, request), SuccessMessages.MOVE_SAVED));
    }
}
