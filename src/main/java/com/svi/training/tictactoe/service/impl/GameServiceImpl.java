package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.entity.Move;
import com.svi.training.tictactoe.entity.Room;
import com.svi.training.tictactoe.enums.ErrorMessages;
import com.svi.training.tictactoe.enums.GameStatus;
import com.svi.training.tictactoe.enums.PlayerSymbol;
import com.svi.training.tictactoe.event.GameChangedEvent;
import com.svi.training.tictactoe.event.GameMoveRejectedEvent;
import com.svi.training.tictactoe.exception.InvalidMoveException;
import com.svi.training.tictactoe.mapper.GameMapper;
import com.svi.training.tictactoe.mapper.MoveMapper;
import com.svi.training.tictactoe.repository.GameRepository;
import com.svi.training.tictactoe.repository.RoomRepository;
import com.svi.training.tictactoe.service.GameService;
import com.svi.training.tictactoe.util.BoardUtil;
import com.svi.training.tictactoe.util.EntityUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class GameServiceImpl implements GameService {
    private static final Logger log = LoggerFactory.getLogger(GameServiceImpl.class);

    private final GameRepository gameRepository;
    private final RoomRepository roomRepository;
    private final MoveMapper moveMapper;
    private final GameMapper gameMapper;
    private final ApplicationEventPublisher eventPublisher;

    public GameServiceImpl(GameRepository gameRepository, RoomRepository roomRepository,
                           MoveMapper moveMapper, GameMapper gameMapper,
                           ApplicationEventPublisher eventPublisher) {
        this.gameRepository = gameRepository;
        this.roomRepository = roomRepository;
        this.moveMapper = moveMapper;
        this.gameMapper = gameMapper;
        this.eventPublisher = eventPublisher;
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
        gameRepository.create(game.getGameId());
        return game;
    }

    @Override
    public Game getGame(UUID gameId) {
        Room room = EntityUtil.getOrThrow(roomRepository.findByGameId(gameId),
                ErrorMessages.GAME_NOT_FOUND.getMessage());
        return assemble(room, gameId, gameRepository.findByGameId(gameId));
    }

    @Override
    public synchronized Game saveMove(UUID gameId, SaveMoveRequest request) {
        Room room = EntityUtil.getOrThrow(roomRepository.findByGameId(gameId),
                ErrorMessages.GAME_NOT_FOUND.getMessage());
        List<Move> moves = gameRepository.findByGameId(gameId);
        Game game = assemble(room, gameId, moves);

        try {
            if (game.getGameStatus() != GameStatus.IN_PROGRESS) {
                throw new InvalidMoveException(ErrorMessages.GAME_ALREADY_ENDED.getMessage());
            }
            PlayerSymbol playerSymbol = symbolOf(room, request.playerId());
            if (request.symbol() != playerSymbol) {
                throw new InvalidMoveException(ErrorMessages.SYMBOL_MISMATCH.getMessage());
            }
            if (request.location() < 0 || request.location() > 8) {
                throw new InvalidMoveException(ErrorMessages.INVALID_LOCATION.getMessage());
            }
            if (game.getNextSymbol() != playerSymbol) {
                throw new InvalidMoveException(ErrorMessages.NOT_PLAYERS_TURN.getMessage());
            }
            if (game.getBoard().charAt(request.location()) != BoardUtil.EMPTY_CELL) {
                throw new InvalidMoveException(ErrorMessages.CELL_ALREADY_TAKEN.getMessage());
            }

            Move move = moveMapper.toEntity(gameId, request, playerSymbol, Instant.now());
            gameRepository.append(move);
            List<Move> updatedMoves = new ArrayList<>(moves);
            updatedMoves.add(move);
            Game updated = assemble(room, gameId, updatedMoves);
            eventPublisher.publishEvent(
                    new GameChangedEvent(room.getRoomId(), gameMapper.toGameInfoResponse(updated)));
            return updated;
        } catch (InvalidMoveException ex) {
            log.warn("Move rejected gameId={} playerId={} reason={}",
                    gameId, request.playerId(), ex.getMessage());
            eventPublisher.publishEvent(
                    new GameMoveRejectedEvent(room.getRoomId(), request.playerId(), ex.getMessage()));
            throw ex;
        }
    }

    private Game assemble(Room room, UUID gameId, List<Move> moves) {
        String board = BoardUtil.EMPTY_BOARD;
        for (Move move : moves) {
            board = BoardUtil.applyMove(board, move.getLocation(), move.getSymbol());
        }
        boolean finished = BoardUtil.winnerOf(board) != null || moves.size() == 9;

        Game game = new Game();
        game.setGameId(gameId);
        game.setRoomId(room.getRoomId());
        game.setHostPlayerId(room.getHostPlayerId());
        game.setGuestPlayerId(room.getGuestPlayerId());
        game.setBoard(board);
        game.setGameStatus(finished ? GameStatus.COMPLETED : GameStatus.IN_PROGRESS);
        game.setNextSymbol(finished ? null
                : moves.isEmpty() ? PlayerSymbol.X
                : moves.getLast().getSymbol() == PlayerSymbol.X ? PlayerSymbol.O : PlayerSymbol.X);
        return game;
    }

    private PlayerSymbol symbolOf(Room room, UUID playerId) {
        if (room.getHostPlayerId().equals(playerId)) {
            return PlayerSymbol.X;
        }
        if (room.getGuestPlayerId() != null && room.getGuestPlayerId().equals(playerId)) {
            return PlayerSymbol.O;
        }
        throw new InvalidMoveException(ErrorMessages.PLAYER_NOT_IN_GAME.getMessage());
    }
}
