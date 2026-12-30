package com.svi.training.tictactoe.mapper;

import com.svi.training.tictactoe.dto.response.game.GameInfoResponse;
import com.svi.training.tictactoe.dto.response.game.EndGameResponse;
import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.util.BoardUtil;
import org.springframework.stereotype.Component;

@Component
public class GameMapper {
    public EndGameResponse toEndGameResponse(Game game) {
        return new EndGameResponse(game.getGameId(), game.getGameStatus(),
                game.getGameStatus().name(), game.getWinnerId(), game.getEndedAt());
    }

    public GameInfoResponse toGameInfoResponse(Game game) {
        return new GameInfoResponse(
                game.getGameId(),
                game.getHostPlayerId(),
                game.getHostPlayerName(),
                game.getGuestPlayerId(),
                game.getGuestPlayerName(),
                game.getGameStatus(),
                BoardUtil.toCells(game.getBoard()),
                game.getNextSymbol(),
                game.getWinnerId(),
                game.getEndedAt(),
                game.getCreatedAt()
        );
    }
}
