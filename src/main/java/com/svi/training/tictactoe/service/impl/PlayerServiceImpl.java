package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.request.player.CreatePlayerRequest;
import com.svi.training.tictactoe.dto.response.player.CreatePlayerResponse;
import com.svi.training.tictactoe.entity.Player;
import com.svi.training.tictactoe.exception.DuplicateNameException;
import com.svi.training.tictactoe.enums.ErrorMessages;
import com.svi.training.tictactoe.dto.response.player.PlayerInfoResponse;
import com.svi.training.tictactoe.util.EntityUtil;
import com.svi.training.tictactoe.mapper.PlayerMapper;
import com.svi.training.tictactoe.repository.PlayerRepository;
import com.svi.training.tictactoe.service.PlayerService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PlayerServiceImpl implements PlayerService {
    private final PlayerRepository playerRepository;
    private final PlayerMapper playerMapper;

    public PlayerServiceImpl(PlayerRepository playerRepository, PlayerMapper playerMapper) {
        this.playerRepository = playerRepository;
        this.playerMapper = playerMapper;
    }

    @Override
    public PlayerInfoResponse getPlayer(UUID playerId) {
        return playerMapper.toInfo(EntityUtil.getOrThrow(playerRepository.findById(playerId),
                ErrorMessages.PLAYER_NOT_FOUND.getMessage()));
    }

    @Override
    public List<PlayerInfoResponse> getPlayers() {
        return playerRepository.findAll().stream().map(playerMapper::toInfo).toList();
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
}
