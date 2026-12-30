
package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.request.game.EndGameRequest;
import com.svi.training.tictactoe.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe.dto.response.game.ReplayResponse;
import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.entity.Move;
import com.svi.training.tictactoe.enums.EndReason;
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
import com.svi.training.tictactoe.service.LifecycleLock;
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

    private static final int BOARD_SIZE = 9;

    private final GameRepository games;
    private final PlayerRepository players;
    private final MoveMapper moveMapper;
    private final ApplicationEventPublisher events;
    private final LifecycleLock lock;

    public GameServiceImpl(
            GameRepository games,
            PlayerRepository players,
            MoveMapper moveMapper,
            ApplicationEventPublisher events,
            LifecycleLock lock
    ) {
        this.games = games;
        this.players = players;
        this.moveMapper = moveMapper;
        this.events = events;
        this.lock = lock;
    }

    @Override
    public Game startGame(UUID roomId, UUID hostPlayerId, UUID guestPlayerId) {
        Game game = new Game();
        game.setGameId(UUID.randomUUID());
        game.setRoomId(roomId);
        game.setHostPlayerId(hostPlayerId);
        game.setGuestPlayerId(guestPlayerId);
        game.setGameStatus(GameStatus.IN_PROGRESS);
        game.setBoard(BoardUtil.EMPTY_BOARD);
        game.setNextSymbol(PlayerSymbol.X);
        game.setCreatedAt(Instant.now());

        games.save(game);

        players.addGame(hostPlayerId, game.getGameId());
        players.addGame(guestPlayerId, game.getGameId());

        return game;
    }

    @Override
    public Game getGame(UUID gameId) {
        Game game = EntityUtil.getOrThrow(
                games.findById(gameId),
                ErrorMessages.GAME_NOT_FOUND.getMessage()
        );

        if (game.getGameStatus() == GameStatus.IN_PROGRESS) {
            List<Move> saved = games.findMovesByGameId(gameId);
            String board = BoardUtil.EMPTY_BOARD;

            for (Move move : saved) {
                board = BoardUtil.applyMove(board, move.getLocation(), move.getSymbol());
            }

            if (!board.equals(game.getBoard())) {
                applyBoard(game, board, saved);
                games.save(game);
            }
        }

        return game;
    }

    @Override
    public Game endGame(UUID gameId, EndGameRequest request) {
        Game game = getGame(gameId);

        if (game.getGameStatus() != GameStatus.IN_PROGRESS) {
            throw new GameConflictException(ErrorMessages.GAME_ALREADY_ENDED.getMessage());
        }

        PlayerSymbol symbol = symbolOf(game, request.playerId());

        game.setGameStatus(GameStatus.ABANDONED);
        game.setWinnerId(playerIdOf(game, opponentOf(symbol)));
        game.setEndReason(EndReason.FORFEIT);
        game.setNextSymbol(null);
        game.setEndedAt(Instant.now());

        games.save(game);

        return game;
    }

    @Override
    public ReplayResponse getReplay(UUID gameId) {
        synchronized (lock) {
            Game game = getGame(gameId);

            List<Move> moves = games.findMovesByGameId(gameId);

            List<ReplayResponse.MoveView> views = new ArrayList<>();

            for (int i = 0; i < moves.size(); i++) {
                Move move = moves.get(i);

                views.add(new ReplayResponse.MoveView(
                        i + 1,
                        move.getPlayerId(),
                        move.getSymbol(),
                        move.getLocation(),
                        move.getDateSave()
                ));
            }

            return new ReplayResponse(game.getGameId(), views);
        }
    }

    @Override
    public Game saveMove(UUID gameId, SaveMoveRequest request) {
        Game game = getGame(gameId);

        if (game.getGameStatus() != GameStatus.IN_PROGRESS) {
            rejectMove(game, request.playerId(), ErrorMessages.GAME_ALREADY_ENDED.getMessage());
        }

        PlayerSymbol symbol = symbolOf(game, request.playerId());

        if (request.symbol() != symbol) {
            rejectMove(game, request.playerId(), ErrorMessages.SYMBOL_MISMATCH.getMessage());
        }

        if (game.getNextSymbol() != symbol) {
            rejectMove(game, request.playerId(), ErrorMessages.NOT_PLAYERS_TURN.getMessage()
            );
        }

        if (request.location() < 0 || request.location() >= BOARD_SIZE) {
            rejectMove(game, request.playerId(), ErrorMessages.INVALID_LOCATION.getMessage());
        }

        if (game.getBoard().charAt(request.location()) != BoardUtil.EMPTY_CELL) {
            rejectMove(game, request.playerId(), ErrorMessages.CELL_ALREADY_TAKEN.getMessage());
        }

        Move move = moveMapper.toEntity(gameId, request, symbol, Instant.now());

        games.saveMove(move);

        String board = BoardUtil.applyMove(game.getBoard(), move.getLocation(), symbol);

        applyBoard(game, board, games.findMovesByGameId(gameId));
        games.save(game);

        return game;
    }

    private void rejectMove(Game game, UUID playerId, String message) {
        events.publishEvent(new GameMoveRejectedEvent(game.getRoomId(), playerId, message));

        throw new InvalidMoveException(message);
    }

    private void applyBoard(Game game, String board, List<Move> saved) {
        game.setBoard(board);

        PlayerSymbol winner = BoardUtil.winnerOf(board);

        if (winner != null) {
            completeGame(game, EndReason.WIN, playerIdOf(game, winner), saved);
        } else if (saved.size() == BOARD_SIZE) {
            completeGame(game, EndReason.DRAW, null, saved);
        } else {
            game.setNextSymbol(nextSymbolAfter(saved.size()));
        }
    }

    private void completeGame(
            Game game,
            EndReason reason,
            UUID winnerId,
            List<Move> saved
    ) {
        game.setGameStatus(GameStatus.COMPLETED);
        game.setEndReason(reason);
        game.setWinnerId(winnerId);
        game.setNextSymbol(null);
        game.setEndedAt(saved.getLast().getDateSave());
    }

    private PlayerSymbol nextSymbolAfter(int moveCount) {
        return moveCount % 2 == 0
                ? PlayerSymbol.X
                : PlayerSymbol.O;
    }

    private PlayerSymbol opponentOf(PlayerSymbol symbol) {
        return symbol == PlayerSymbol.X
                ? PlayerSymbol.O
                : PlayerSymbol.X;
    }

    private UUID playerIdOf(Game game, PlayerSymbol symbol) {
        return symbol == PlayerSymbol.X
                ? game.getHostPlayerId()
                : game.getGuestPlayerId();
    }

    private PlayerSymbol symbolOf(Game game, UUID id) {
        if (game.getHostPlayerId().equals(id)) {
            return PlayerSymbol.X;
        }

        if (game.getGuestPlayerId().equals(id)) {
            return PlayerSymbol.O;
        }

        throw new InvalidMoveException(
                ErrorMessages.PLAYER_NOT_IN_GAME.getMessage()
        );
    }
}
