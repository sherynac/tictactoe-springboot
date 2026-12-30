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
    }

    @Override
    public void save(Player player) {
        Path file = playersPath.resolve(player.getPlayerId() + "_info.txt");
        List<String> values = List.of(
                player.getPlayerName(),
                player.getPlayerStatus().name(),
                FileUtil.formatOptionalUuid(player.getCurrentRoomId()),
                player.getGameIds().isEmpty() ? "-" : String.join("|", player.getGameIds().stream().map(UUID::toString).toList())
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
        if (values.size() != 4) {
            throw new IllegalStateException("Invalid player info file: " + path);
        }
        Player player = new Player();
        player.setPlayerId(UUID.fromString(path.getFileName().toString().replace("_info.txt", "")));
        player.setPlayerName(values.get(0));
        player.setPlayerStatus(PlayerStatus.valueOf(values.get(1).trim()));
        player.setCurrentRoomId(FileUtil.parseOptionalUuid(values.get(2).trim()));
        if (!"-".equals(values.get(3))) {
            for (String id : values.get(3).split("[|]")) {
                player.getGameIds().add(UUID.fromString(id));
            }
        }
        return player;
    }
}
