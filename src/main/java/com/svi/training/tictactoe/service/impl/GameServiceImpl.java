package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.entity.Room;
import com.svi.training.tictactoe.enums.ErrorMessages;
import com.svi.training.tictactoe.enums.GameStatus;
import com.svi.training.tictactoe.enums.PlayerSymbol;
import com.svi.training.tictactoe.repository.GameRepository;
import com.svi.training.tictactoe.service.GameService;
import com.svi.training.tictactoe.util.BoardUtil;
import com.svi.training.tictactoe.util.EntityUtil;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GameServiceImpl implements GameService {
    private final GameRepository gameRepository;

    public GameServiceImpl(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    @Override
    public Game startGame(Room room) {
        Game game = new Game();
        game.setGameId(UUID.randomUUID());
        game.setRoomId(room.getRoomId());
        game.setHostPlayerId(room.getHostPlayerId());
        game.setGuestPlayerId(room.getGuestPlayerId());
        game.setGameStatus(GameStatus.IN_PROGRESS);
        game.setBoard(BoardUtil.EMPTY_BOARD);
        game.setNextSymbol(PlayerSymbol.X);
        gameRepository.save(game);
        return game;
    }

    @Override
    public Game getGame(UUID gameId) {
        return EntityUtil.getOrThrow(gameRepository.findById(gameId),
                ErrorMessages.GAME_NOT_FOUND.getMessage());
    }
}
