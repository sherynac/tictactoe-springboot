package com.svi.training.tictactoe.mapper;

import com.svi.training.tictactoe.dto.response.game.GameInfoResponse;
import com.svi.training.tictactoe.dto.response.game.EndGameResponse;
import com.svi.training.tictactoe.dto.response.game.GameSummaryResponse;
import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.enums.ErrorMessages;
import com.svi.training.tictactoe.repository.PlayerRepository;
import com.svi.training.tictactoe.util.BoardUtil;
import com.svi.training.tictactoe.util.EntityUtil;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class GameMapper {
    private final PlayerRepository players;

    public GameMapper(PlayerRepository players) { this.players = players; }

    public EndGameResponse toEndGameResponse(Game game) {
        return new EndGameResponse(game.getGameId(), game.getGameStatus(),
                game.getGameStatus().name(), game.getWinnerId(), game.getEndedAt());
    }

    public GameSummaryResponse toGameSummaryResponse(Game game) {
        return new GameSummaryResponse(
                game.getGameId(),
                game.getHostPlayerId(), nameOf(game.getHostPlayerId()),
                game.getGuestPlayerId(), nameOf(game.getGuestPlayerId()),
                game.getGameStatus(), game.getWinnerId(), game.getCreatedAt());
    }

    // TODO: check if used
    public GameInfoResponse toGameInfoResponse(Game game) {
        return new GameInfoResponse(game.getGameId(), game.getHostPlayerId(), nameOf(game.getHostPlayerId()),
                game.getGuestPlayerId(), nameOf(game.getGuestPlayerId()), game.getGameStatus(),
                BoardUtil.toCells(game.getBoard()), game.getNextSymbol(), game.getWinnerId(),
                game.getEndedAt(), game.getCreatedAt(), game.getEndReason());
    }

    private String nameOf(UUID playerId) {
        return EntityUtil.getOrThrow(players.findById(playerId), ErrorMessages.PLAYER_NOT_FOUND.getMessage()).getPlayerName();
    }
}
