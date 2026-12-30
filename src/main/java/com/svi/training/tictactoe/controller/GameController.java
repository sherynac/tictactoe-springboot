package com.svi.training.tictactoe.controller;

import com.svi.training.tictactoe.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe.dto.request.game.EndGameRequest;
import com.svi.training.tictactoe.dto.response.game.EndGameResponse;
import com.svi.training.tictactoe.dto.response.game.GameInfoResponse;
import com.svi.training.tictactoe.dto.response.game.ReplayResponse;
import com.svi.training.tictactoe.service.RoomGameCoordinator;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/games")
public class GameController {

    private final RoomGameCoordinator coordinator;

    public GameController(RoomGameCoordinator coordinator) {
        this.coordinator = coordinator;
    }

    @PostMapping("/{gameId}/end")
    public ResponseEntity<EndGameResponse> endGame(@PathVariable UUID gameId,
                                                   @Valid @RequestBody EndGameRequest request) {
        EndGameResponse response = coordinator.endGame(gameId, request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @PostMapping("/{gameId}/moves")
    public ResponseEntity<GameInfoResponse> saveMove(@PathVariable UUID gameId,
                                                     @Valid @RequestBody SaveMoveRequest request) {
        GameInfoResponse response = coordinator.saveMove(gameId, request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @GetMapping("/{gameId}/replay")
    public ResponseEntity<ReplayResponse> getReplay(@PathVariable UUID gameId) {
        ReplayResponse response = coordinator.getReplay(gameId);
        return ResponseEntity.ok(response);
    }
}
