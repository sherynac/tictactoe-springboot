package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.request.player.CreatePlayerRequest;
import com.svi.training.tictactoe.dto.response.player.CreatePlayerResponse;
import com.svi.training.tictactoe.dto.response.player.PlayerStatsResponse;
import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.entity.Player;
import com.svi.training.tictactoe.enums.GameStatus;
import com.svi.training.tictactoe.exception.DuplicateNameException;
import com.svi.training.tictactoe.enums.ErrorMessages;
import com.svi.training.tictactoe.dto.response.player.PlayerInfoResponse;
import com.svi.training.tictactoe.mapper.PlayerMapper;
import com.svi.training.tictactoe.repository.GameRepository;
import com.svi.training.tictactoe.repository.PlayerRepository;
import com.svi.training.tictactoe.service.PlayerService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PlayerServiceImpl implements PlayerService {
    private final PlayerRepository playerRepository;
    private final GameRepository gameRepository;
    private final PlayerMapper playerMapper;

    public PlayerServiceImpl(PlayerRepository playerRepository, GameRepository gameRepository, PlayerMapper playerMapper) {
        this.playerRepository = playerRepository;
        this.gameRepository = gameRepository;
        this.playerMapper = playerMapper;
    }

    @Override
    public List<PlayerInfoResponse> getPlayers() {
        return playerRepository.findAll().stream()
                .map(playerMapper::toInfo)
                .toList();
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
            stats.add(new PlayerStatsResponse(player.getPlayerId(), player.getPlayerName(), played, wins));
        }
        return stats;
    }

    private List<Game> gamesOf(Player player) {
        return player.getGameIds().stream()
                .map(gameRepository::findById)
                .flatMap(Optional::stream)
                .toList();
    }
}
