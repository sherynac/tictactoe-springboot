package com.svi.training.tictactoe.repository.impl;

import com.svi.training.tictactoe.config.RecordsConfig;
import com.svi.training.tictactoe.entity.Move;
import com.svi.training.tictactoe.enums.PlayerSymbol;
import com.svi.training.tictactoe.repository.GameRepository;
import com.svi.training.tictactoe.util.FileUtil;
import org.springframework.stereotype.Repository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public class GameRepositoryImpl implements GameRepository {
    private static final int FIELD_COUNT = 5;

    private final Path gamesPath;

    public GameRepositoryImpl(RecordsConfig config) {
        this.gamesPath = config.getGamesPath();
    }

    @Override
    public void create(UUID gameId) {
        FileUtil.writeText(fileOf(gameId), "");
    }

    @Override
    public void append(Move move) {
        FileUtil.appendLine(fileOf(move.getGameId()), FileUtil.formatRecord(List.of(
                move.getGameId().toString(),
                move.getPlayerId().toString(),
                move.getSymbol().name(),
                Integer.toString(move.getLocation()),
                move.getDateSave().toString()
        )));
    }

    @Override
    public List<Move> findByGameId(UUID gameId) {
        Path file = fileOf(gameId);
        if (!Files.exists(file)) {
            return List.of();
        }
        return FileUtil.readLines(file).stream()
                .map(line -> toMove(file, line))
                .toList();
    }

    private Path fileOf(UUID gameId) {
        return gamesPath.resolve(gameId + ".txt");
    }

    private Move toMove(Path file, String line) {
        List<String> values = FileUtil.parseRecord(line);
        if (values.size() != FIELD_COUNT) {
            throw new IllegalStateException("Invalid move file: " + file);
        }
        Move move = new Move();
        move.setGameId(UUID.fromString(values.get(0)));
        move.setPlayerId(UUID.fromString(values.get(1)));
        move.setSymbol(PlayerSymbol.valueOf(values.get(2)));
        move.setLocation(Integer.parseInt(values.get(3)));
        move.setDateSave(Instant.parse(values.get(4)));
        return move;
    }
}
