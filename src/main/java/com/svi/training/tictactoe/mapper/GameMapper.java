package com.svi.training.tictactoe.mapper;

import com.svi.training.tictactoe.dto.response.game.GameInfoResponse;
import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.util.BoardUtil;
import org.springframework.stereotype.Component;

@Component
public class GameMapper {
    public GameInfoResponse toGameInfoResponse(Game game) {
        return new GameInfoResponse(
                game.getGameId(),
                game.getHostPlayerId(),
                game.getGuestPlayerId(),
                game.getGameStatus(),
                BoardUtil.toCells(game.getBoard()),
                game.getNextSymbol()
        );
    }
}
