package com.svi.training.tictactoe.repository.impl;

import com.svi.training.tictactoe.config.RecordsConfig;
import com.svi.training.tictactoe.entity.Player;
import com.svi.training.tictactoe.enums.PlayerStatus;
import com.svi.training.tictactoe.repository.PlayerRepository;
import com.svi.training.tictactoe.util.FileUtils;
import com.svi.training.tictactoe.util.CsvUtils;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PlayerRepositoryImpl implements PlayerRepository {
    private final Path playersPath;

    public PlayerRepositoryImpl(RecordsConfig config) {
        this.playersPath = config.getPlayersPath();
    }

    @Override
    public void save(Player player) {
        Path file = playersPath.resolve(player.getPlayerId() + "_info.txt");
        List<String> values = List.of(
                player.getPlayerId().toString(),
                player.getPlayerName(),
                player.getPlayerStatus().name()
        );
        FileUtils.writeText(file, CsvUtils.formatRecord(values));
    }

    @Override
    public Optional<Player> findById(UUID playerId) {
        Path file = playersPath.resolve(playerId + "_info.txt");
        return java.nio.file.Files.exists(file) ? Optional.of(readPlayerInfo(file)) : Optional.empty();
    }

    @Override
    public boolean existsByName(String name) {
        for (Path path : FileUtils.listFiles(playersPath, "*_info.txt")) {
            if (readPlayerInfo(path).getPlayerName().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    private Player readPlayerInfo(Path path) {
        List<String> values = CsvUtils.parseRecord(FileUtils.readText(path));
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
