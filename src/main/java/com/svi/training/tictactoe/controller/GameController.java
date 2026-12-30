package com.svi.training.tictactoe.controller;

import com.svi.training.tictactoe.dto.common.ApiResponse;
import com.svi.training.tictactoe.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe.dto.response.game.GameInfoResponse;
import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.enums.SuccessMessages;
import com.svi.training.tictactoe.mapper.GameMapper;
import com.svi.training.tictactoe.service.GameService;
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

    private final GameService gameService;
    private final GameMapper gameMapper;

    public GameController(GameService gameService, GameMapper gameMapper) {
        this.gameService = gameService;
        this.gameMapper = gameMapper;
    }

    @PostMapping("/{gameId}/moves")
    public ResponseEntity<ApiResponse<GameInfoResponse>> saveMove(@PathVariable UUID gameId,
                                                                    @Valid @RequestBody SaveMoveRequest request) {
        Game updatedGame = gameService.saveMove(gameId, request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(gameMapper.toGameInfoResponse(updatedGame), SuccessMessages.MOVE_SAVED));
    }
}
