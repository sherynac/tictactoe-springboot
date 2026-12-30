package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.response.game.GameInfoResponse;
import com.svi.training.tictactoe.dto.response.game.ReplayResponse;
import com.svi.training.tictactoe.dto.response.game.PagedGamesResponse;
import com.svi.training.tictactoe.exception.InvalidPaginationException;
import com.svi.training.tictactoe.entity.Move;
import com.svi.training.tictactoe.enums.ErrorMessages;
import com.svi.training.tictactoe.mapper.GameMapper;
import com.svi.training.tictactoe.repository.GameRepository;
import com.svi.training.tictactoe.repository.PlayerRepository;
import com.svi.training.tictactoe.repository.RoomRepository;
import com.svi.training.tictactoe.service.GameService;
import com.svi.training.tictactoe.service.HistoryService;
import com.svi.training.tictactoe.service.LifecycleLock;
import com.svi.training.tictactoe.util.EntityUtil;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class HistoryServiceImpl implements HistoryService {
    private static final Logger log = LoggerFactory.getLogger(HistoryServiceImpl.class);
    private static final int MAX_PAGE_SIZE = 100;
    private final RoomRepository rooms;
    private final GameRepository games;
    private final PlayerRepository players;
    private final GameService gameService;
    private final GameMapper mapper;
    private final LifecycleLock lock;

    public HistoryServiceImpl(RoomRepository rooms, GameRepository games, PlayerRepository players,
                              GameService gameService, GameMapper mapper, LifecycleLock lock) {
        this.rooms = rooms;
        this.games = games;
        this.players = players;
        this.gameService = gameService;
        this.mapper = mapper;
        this.lock = lock;
    }

    @Override
    public GameInfoResponse getGame(UUID gameId) {
        synchronized (lock) {
            return mapper.toGameInfoResponse(gameService.getGame(gameId));
        }
    }

    @Override
    public List<GameInfoResponse> getGames(UUID playerId) {
        synchronized (lock) {
            if (playerId != null) {
                EntityUtil.getOrThrow(players.findById(playerId), ErrorMessages.PLAYER_NOT_FOUND.getMessage());
            }
            return rooms.findAll().stream()
                    .flatMap(room -> room.getGameIds().stream())
                    .flatMap(id -> readGameSafely(id).stream())
                    .filter(game -> playerId == null || playerId.equals(game.getHostPlayerId())
                            || playerId.equals(game.getGuestPlayerId()))
                    .map(mapper::toGameInfoResponse).toList();
        }
    }

    @Override
    public PagedGamesResponse getPlayerGamesPage(UUID playerId, int page, int size) {
        if (page < 1 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidPaginationException(ErrorMessages.INVALID_PAGINATION.getMessage());
        }
        List<GameInfoResponse> all = getGames(playerId).stream()
                .sorted(Comparator.comparing(GameInfoResponse::createdAt,
                        Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(GameInfoResponse::gameId)).toList();
        List<GameInfoResponse> items = all.stream().skip((long) (page - 1) * size).limit(size).toList();
        return new PagedGamesResponse(items, page, size, all.size());
    }

    private Optional<com.svi.training.tictactoe.entity.Game> readGameSafely(UUID gameId) {
        try {
            return Optional.of(gameService.getGame(gameId));
        } catch (RuntimeException ex) {
            log.warn("Skipping unreadable game {}", gameId, ex);
            return Optional.empty();
        }
    }

    @Override
    public ReplayResponse getReplay(UUID gameId) {
        synchronized (lock) {
            gameService.getGame(gameId);
            List<Move> moves = games.findByGameId(gameId);
            List<ReplayResponse.MoveView> views = new ArrayList<>();
            for (Move move : moves) {
                views.add(new ReplayResponse.MoveView(views.size() + 1, move.getPlayerId(),
                        move.getSymbol(), move.getLocation(), move.getDateSave()));
            }
            return new ReplayResponse(gameId, views);
        }
    }
}
