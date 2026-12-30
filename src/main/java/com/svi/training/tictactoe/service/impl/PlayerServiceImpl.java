package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.request.player.CreatePlayerRequest;
import com.svi.training.tictactoe.dto.response.player.CreatePlayerResponse;
import com.svi.training.tictactoe.entity.Player;
import com.svi.training.tictactoe.exception.DuplicateNameException;
import com.svi.training.tictactoe.mapper.PlayerMapper;
import com.svi.training.tictactoe.repository.PlayerRepository;
import com.svi.training.tictactoe.service.PlayerService;
import org.springframework.stereotype.Service;

@Service
public class PlayerServiceImpl implements PlayerService {

    private final PlayerRepository playerRepository;
    private final PlayerMapper playerMapper;

    public PlayerServiceImpl(PlayerRepository playerRepository, PlayerMapper playerMapper) {
        this.playerRepository = playerRepository;
        this.playerMapper = playerMapper;
    }

    @Override
    public synchronized CreatePlayerResponse createPlayer(CreatePlayerRequest request) {
        String playerName = request.playerName().trim();
        if (playerRepository.existsByName(playerName)) {
            throw new DuplicateNameException("Player name already exists: " + playerName);
        }
        Player player = playerMapper.toEntity(request);
        playerRepository.save(player);

        return playerMapper.toResponse(player);
    }
}
