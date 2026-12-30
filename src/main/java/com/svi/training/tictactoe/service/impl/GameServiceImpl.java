package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.request.game.EndGameRequest;
import com.svi.training.tictactoe.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.entity.GameParticipants;
import com.svi.training.tictactoe.entity.GameTermination;
import com.svi.training.tictactoe.entity.Move;
import com.svi.training.tictactoe.enums.ErrorMessages;
import com.svi.training.tictactoe.enums.GameStatus;
import com.svi.training.tictactoe.enums.PlayerSymbol;
import com.svi.training.tictactoe.event.GameMoveRejectedEvent;
import com.svi.training.tictactoe.exception.GameConflictException;
import com.svi.training.tictactoe.exception.InvalidMoveException;
import com.svi.training.tictactoe.mapper.MoveMapper;
import com.svi.training.tictactoe.repository.GameRepository;
import com.svi.training.tictactoe.repository.PlayerRepository;
import com.svi.training.tictactoe.service.GameService;
import com.svi.training.tictactoe.util.BoardUtil;
import com.svi.training.tictactoe.util.EntityUtil;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class GameServiceImpl implements GameService {
    private final GameRepository games;
    private final PlayerRepository players;
    private final MoveMapper moveMapper;
    private final ApplicationEventPublisher events;

    public GameServiceImpl(GameRepository games, PlayerRepository players,
                           MoveMapper moveMapper, ApplicationEventPublisher events) {
        this.games = games;
        this.players = players;
        this.moveMapper = moveMapper;
        this.events = events;
    }

    @Override
    public Game startGame(UUID roomId, UUID hostPlayerId, UUID guestPlayerId) {
        GameParticipants participants = new GameParticipants(UUID.randomUUID(), roomId, hostPlayerId, guestPlayerId, Instant.now());
        Game game = assemble(participants, List.of());
        games.create(participants);
        return game;
    }

    @Override
    public Game getGame(UUID gameId) {
        GameParticipants participants = participantsOf(gameId);
        return assemble(participants, games.findByGameId(gameId));
    }

    @Override
    public Game endGame(UUID gameId, EndGameRequest request) {
        GameParticipants participants = participantsOf(gameId);
        List<Move> moves = games.findByGameId(gameId);
        Game game = assemble(participants, moves);
        if (game.getGameStatus() != GameStatus.IN_PROGRESS) {
            throw new GameConflictException(ErrorMessages.GAME_ALREADY_ENDED.getMessage());
        }
        PlayerSymbol symbol = symbolOf(participants, request.playerId());
        UUID winner = symbol == PlayerSymbol.X ? participants.guestPlayerId() : participants.hostPlayerId();
        games.saveTermination(new GameTermination(gameId, request.playerId(), winner, Instant.now()));
        return assemble(participants, moves);
    }

    @Override
    public Game saveMove(UUID gameId, SaveMoveRequest request) {
        GameParticipants participants = participantsOf(gameId);
        List<Move> moves = games.findByGameId(gameId);
        Game game = assemble(participants, moves);
        try {
            if (game.getGameStatus() != GameStatus.IN_PROGRESS) {
                throw new InvalidMoveException(ErrorMessages.GAME_ALREADY_ENDED.getMessage());
            }
            PlayerSymbol symbol = symbolOf(participants, request.playerId());
            if (request.symbol() != symbol) {
                throw new InvalidMoveException(ErrorMessages.SYMBOL_MISMATCH.getMessage());
            }
            if (request.location() < 0 || request.location() > 8) {
                throw new InvalidMoveException(ErrorMessages.INVALID_LOCATION.getMessage());
            }
            if (game.getNextSymbol() != symbol) {
                throw new InvalidMoveException(ErrorMessages.NOT_PLAYERS_TURN.getMessage());
            }
            if (game.getBoard().charAt(request.location()) != BoardUtil.EMPTY_CELL) {
                throw new InvalidMoveException(ErrorMessages.CELL_ALREADY_TAKEN.getMessage());
            }
            Move move = moveMapper.toEntity(gameId, request, symbol, Instant.now());
            games.append(move);
            List<Move> updated = new ArrayList<>(moves);
            updated.add(move);
            return assemble(participants, updated);
        } catch (InvalidMoveException ex) {
            events.publishEvent(new GameMoveRejectedEvent(participants.roomId(), request.playerId(), ex.getMessage()));
            throw ex;
        }
    }

    private GameParticipants participantsOf(UUID gameId) {
        return EntityUtil.getOrThrow(games.findParticipants(gameId), ErrorMessages.GAME_NOT_FOUND.getMessage());
    }

    private Game assemble(GameParticipants participants, List<Move> moves) {
        String board = BoardUtil.EMPTY_BOARD;
        for (Move move : moves) {
            board = BoardUtil.applyMove(board, move.getLocation(), move.getSymbol());
        }
        GameTermination termination = games.findTerminationByGameId(participants.gameId()).orElse(null);
        PlayerSymbol winner = BoardUtil.winnerOf(board);
        boolean finished = termination != null || winner != null || moves.size() == 9;
        Game game = new Game();
        game.setGameId(participants.gameId());
        game.setRoomId(participants.roomId());
        game.setCreatedAt(participants.createdAt() != null ? participants.createdAt()
                : moves.isEmpty() ? null : moves.getFirst().getDateSave());
        game.setHostPlayerId(participants.hostPlayerId());
        game.setGuestPlayerId(participants.guestPlayerId());
        game.setHostPlayerName(EntityUtil.getOrThrow(players.findById(participants.hostPlayerId()),
                ErrorMessages.PLAYER_NOT_FOUND.getMessage()).getPlayerName());
        game.setGuestPlayerName(EntityUtil.getOrThrow(players.findById(participants.guestPlayerId()),
                ErrorMessages.PLAYER_NOT_FOUND.getMessage()).getPlayerName());
        game.setBoard(board);
        game.setGameStatus(termination != null ? GameStatus.ABANDONED
                : finished ? GameStatus.COMPLETED : GameStatus.IN_PROGRESS);
        if (termination != null) {
            game.setWinnerId(termination.winnerId());
            game.setEndedAt(termination.endedAt());
        } else if (finished) {
            game.setWinnerId(winner == null ? null : winner == PlayerSymbol.X
                    ? participants.hostPlayerId() : participants.guestPlayerId());
            game.setEndedAt(moves.getLast().getDateSave());
        }
        game.setNextSymbol(finished ? null : moves.isEmpty() ? PlayerSymbol.X
                : moves.getLast().getSymbol() == PlayerSymbol.X ? PlayerSymbol.O : PlayerSymbol.X);
        return game;
    }

    private PlayerSymbol symbolOf(GameParticipants participants, UUID playerId) {
        if (participants.hostPlayerId().equals(playerId)) {
            return PlayerSymbol.X;
        }
        if (participants.guestPlayerId().equals(playerId)) {
            return PlayerSymbol.O;
        }
        throw new InvalidMoveException(ErrorMessages.PLAYER_NOT_IN_GAME.getMessage());
    }
}
