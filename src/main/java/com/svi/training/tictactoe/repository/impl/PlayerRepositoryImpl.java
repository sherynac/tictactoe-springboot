package com.svi.training.tictactoe.repository.impl;

import com.svi.training.tictactoe.config.RecordsConfig;
import com.svi.training.tictactoe.entity.Player;
import com.svi.training.tictactoe.enums.PlayerStatus;
import com.svi.training.tictactoe.repository.PlayerRepository;
import com.svi.training.tictactoe.util.FileUtils;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.util.List;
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
        List<String> lines = List.of(
                player.getPlayerId().toString(),
                player.getPlayerName(),
                player.getPlayerStatus().name()
        );
        FileUtils.writeLines(file, lines);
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
        List<String> lines = FileUtils.readLines(path);
        if (lines.size() < 3) {
            throw new IllegalStateException("Invalid player info file: " + path);
        }
        Player player = new Player();
        player.setPlayerId(UUID.fromString(lines.get(0).trim()));
        player.setPlayerName(lines.get(1));
        player.setPlayerStatus(PlayerStatus.valueOf(lines.get(2).trim()));
        return player;
    }
}
