package com.svi.training.tictactoe.repository.impl;

import com.svi.training.tictactoe.config.RecordsConfig;
import com.svi.training.tictactoe.entity.Player;
import com.svi.training.tictactoe.enums.PlayerStatus;
import com.svi.training.tictactoe.repository.PlayerRepository;
import com.svi.training.tictactoe.util.FileUtil;
import org.springframework.stereotype.Repository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PlayerRepositoryImpl implements PlayerRepository {
    private static final Logger log = LoggerFactory.getLogger(PlayerRepositoryImpl.class);
    private final Path playersPath;

    public PlayerRepositoryImpl(RecordsConfig config) {
        this.playersPath = config.getPlayersPath();
        FileUtil.createDirectories(playersPath);
    }

    @Override
    public void save(Player player) {
        Path file = playersPath.resolve(player.getPlayerId() + "_info.txt");
        List<String> values = List.of(
                player.getPlayerId().toString(),
                player.getPlayerName(),
                player.getPlayerStatus().name()
        );
        FileUtil.writeText(file, FileUtil.formatRecord(values));
    }

    @Override
    public Optional<Player> findById(UUID playerId) {
        Path file = playersPath.resolve(playerId + "_info.txt");
        return java.nio.file.Files.exists(file) ? readSafely(file) : Optional.empty();
    }

    @Override
    public List<Player> findAll() {
        return FileUtil.listFiles(playersPath, "*_info.txt").stream().flatMap(path -> readSafely(path).stream()).toList();
    }

    @Override
    public boolean existsByName(String name) {
        return findAll().stream().anyMatch(player -> player.getPlayerName().equalsIgnoreCase(name));
    }

    private Optional<Player> readSafely(Path path) {
        try {
            return Optional.of(readPlayerInfo(path));
        } catch (RuntimeException ex) {
            log.warn("Skipping unreadable player file {}", path, ex);
            return Optional.empty();
        }
    }

    private Player readPlayerInfo(Path path) {
        List<String> values = FileUtil.parseRecord(FileUtil.readText(path));
        if (values.size() != 3) {
            throw new IllegalStateException("Invalid player info file: " + path);
        }
        Player player = new Player();
        player.setPlayerId(UUID.fromString(values.get(0).trim()));
        player.setPlayerName(values.get(1));
        player.setPlayerStatus(PlayerStatus.valueOf(values.get(2).trim()));
        return player;
    }
}
