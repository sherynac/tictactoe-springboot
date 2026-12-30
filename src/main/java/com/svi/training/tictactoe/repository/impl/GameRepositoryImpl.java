package com.svi.training.tictactoe.repository.impl;

import com.svi.training.tictactoe.config.RecordsConfig;
import com.svi.training.tictactoe.entity.Move;
import com.svi.training.tictactoe.entity.GameTermination;
import com.svi.training.tictactoe.entity.GameParticipants;
import com.svi.training.tictactoe.enums.PlayerSymbol;
import com.svi.training.tictactoe.repository.GameRepository;
import com.svi.training.tictactoe.util.FileUtil;
import org.springframework.stereotype.Repository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class GameRepositoryImpl implements GameRepository {
    private static final int FIELD_COUNT = 5;

    private final Path gamesPath;

    public GameRepositoryImpl(RecordsConfig config) {
        this.gamesPath = config.getGamesPath();
        FileUtil.createDirectories(gamesPath);
    }

    @Override
    public void create(GameParticipants participants) {
        UUID gameId = participants.gameId();
        saveParticipants(participants);
        FileUtil.writeText(fileOf(gameId), "");
    }

    @Override
    public void saveParticipants(GameParticipants participants) {
        UUID gameId = participants.gameId();
        List<String> values = new java.util.ArrayList<>(List.of(gameId.toString(), participants.roomId().toString(),
                participants.hostPlayerId().toString(), participants.guestPlayerId().toString()));
        if (participants.createdAt() != null) {
            values.add(participants.createdAt().toString());
        }
        FileUtil.writeText(metadataFileOf(gameId), FileUtil.formatRecord(values));
    }

    @Override
    public Optional<GameParticipants> findParticipants(UUID gameId) {
        Path file = metadataFileOf(gameId);
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        List<String> values = FileUtil.parseRecord(FileUtil.readText(file));
        if (values.size() != 4 && values.size() != 5) {
            throw new IllegalStateException("Invalid game metadata file: " + file);
        }
        return Optional.of(new GameParticipants(UUID.fromString(values.get(0)), UUID.fromString(values.get(1)),
                UUID.fromString(values.get(2)), UUID.fromString(values.get(3)),
                values.size() == 5 ? Instant.parse(values.get(4)) : null));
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

    @Override
    public void saveTermination(GameTermination termination) {
        FileUtil.writeText(terminationFileOf(termination.gameId()), FileUtil.formatRecord(List.of(
                termination.gameId().toString(),
                termination.playerId().toString(),
                termination.winnerId().toString(),
                termination.endedAt().toString()
        )));
    }

    @Override
    public Optional<GameTermination> findTerminationByGameId(UUID gameId) {
        Path file = terminationFileOf(gameId);
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        List<String> values = FileUtil.parseRecord(FileUtil.readText(file));
        if (values.size() != 4) {
            throw new IllegalStateException("Invalid game termination file: " + file);
        }
        return Optional.of(new GameTermination(
                UUID.fromString(values.get(0)), UUID.fromString(values.get(1)),
                UUID.fromString(values.get(2)), Instant.parse(values.get(3))));
    }

    private Path terminationFileOf(UUID gameId) {
        return gamesPath.resolve(gameId + ".end");
    }

    private Path metadataFileOf(UUID gameId) {
        return gamesPath.resolve(gameId + ".meta");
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
