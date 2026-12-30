package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.request.player.CreatePlayerRequest;
import com.svi.training.tictactoe.dto.response.game.GameSummaryResponse;
import com.svi.training.tictactoe.dto.response.player.CreatePlayerResponse;
import com.svi.training.tictactoe.dto.response.player.PagedGamesResponse;
import com.svi.training.tictactoe.dto.response.player.PlayerStatsResponse;
import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.entity.Player;
import com.svi.training.tictactoe.enums.GameStatus;
import com.svi.training.tictactoe.exception.DuplicateNameException;
import com.svi.training.tictactoe.enums.ErrorMessages;
import com.svi.training.tictactoe.exception.InvalidPaginationException;
import com.svi.training.tictactoe.mapper.GameMapper;
import com.svi.training.tictactoe.mapper.PlayerMapper;
import com.svi.training.tictactoe.repository.GameRepository;
import com.svi.training.tictactoe.repository.PlayerRepository;
import com.svi.training.tictactoe.service.PlayerService;
import com.svi.training.tictactoe.util.EntityUtil;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PlayerServiceImpl implements PlayerService {
    private final PlayerRepository playerRepository;
    private final GameRepository gameRepository;
    private final PlayerMapper playerMapper;
    private final GameMapper gameMapper;
    private static final int PAGE_SIZE = 10;

    public PlayerServiceImpl(PlayerRepository playerRepository, GameRepository gameRepository,
                             PlayerMapper playerMapper, GameMapper gameMapper) {
        this.playerRepository = playerRepository;
        this.gameRepository = gameRepository;
        this.playerMapper = playerMapper;
        this.gameMapper = gameMapper;
    }

    @Override
    public synchronized CreatePlayerResponse createPlayer(CreatePlayerRequest request) {
        String playerName = request.playerName().trim();

        if (playerRepository.existsByName(playerName)) {
            throw new DuplicateNameException(ErrorMessages.PLAYER_NAME_EXISTS.format(playerName));
        }

        Player player = playerMapper.toEntity(request);
        playerRepository.save(player);

        return playerMapper.toResponse(player);
    }

    @Override
    public List<PlayerStatsResponse> getPlayerStats() {
        List<PlayerStatsResponse> stats = new ArrayList<>();
        for (Player player : playerRepository.findAll()) {
            int played = 0;
            int wins = 0;
            for (Game game : gamesOf(player)) {
                if (game.getGameStatus() == GameStatus.IN_PROGRESS) {
                    continue;
                }
                played++;
                if (player.getPlayerId().equals(game.getWinnerId())) {
                    wins++;
                }
            }
            stats.add(playerMapper.toStatsResponse(player, played, wins));
        }
        return stats;
    }

    @Override
    public PagedGamesResponse getPlayerGames(UUID playerId, int page) {
        if (page < 1) {
            throw new InvalidPaginationException(ErrorMessages.INVALID_PAGINATION.getMessage());
        }

        Player player = EntityUtil.getOrThrow(playerRepository.findById(playerId),
                ErrorMessages.PLAYER_NOT_FOUND.getMessage());

        List<Game> games = gamesOf(player).reversed();
        List<GameSummaryResponse> items = games.stream()
                .skip((long) (page - 1) * PAGE_SIZE)
                .limit(PAGE_SIZE)
                .map(gameMapper::toGameSummaryResponse)
                .toList();

        return new PagedGamesResponse(items, page, games.size());
    }

    private List<Game> gamesOf(Player player) {
        return player.getGameIds().stream()
                .map(gameRepository::findById)
                .flatMap(Optional::stream)
                .toList();
    }
}
