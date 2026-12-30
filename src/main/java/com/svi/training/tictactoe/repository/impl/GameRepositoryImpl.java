package com.svi.training.tictactoe.repository.impl;

import com.svi.training.tictactoe.config.RecordsConfig;
import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.entity.Move;
import com.svi.training.tictactoe.enums.EndReason;
import com.svi.training.tictactoe.enums.GameStatus;
import com.svi.training.tictactoe.enums.PlayerSymbol;
import com.svi.training.tictactoe.repository.GameRepository;
import com.svi.training.tictactoe.util.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

@Repository
public class GameRepositoryImpl implements GameRepository {
    private static final Logger log = LoggerFactory.getLogger(GameRepositoryImpl.class);
    private static final String GAME_SUFFIX = "_info.txt";

    private final Path gamesPath;
    private final Path movesPath;

    public GameRepositoryImpl(RecordsConfig config) {
        this.gamesPath = config.getGamesPath();
        this.movesPath = config.getMovesPath();
    }

    @Override
    public void save(Game game) {
        FileUtil.writeText(gameFile(game.getGameId()), FileUtil.formatRecord(List.of(
                game.getRoomId().toString(),
                game.getHostPlayerId().toString(),
                game.getGuestPlayerId().toString(),
                game.getGameStatus().name(),
                game.getBoard(),
                game.getNextSymbol() == null ? "-" : game.getNextSymbol().name(),
                FileUtil.formatOptionalUuid(game.getWinnerId()),
                game.getEndReason() == null ? "-" : game.getEndReason().name(),
                game.getCreatedAt().toString(),
                game.getEndedAt() == null ? "-" : game.getEndedAt().toString())));
    }

    @Override
    public Optional<Game> findById(UUID id) {
        Path file = gameFile(id);
        return Files.exists(file) ? Optional.of(readGame(id, file)) : Optional.empty();
    }

    @Override
    public List<Game> findAll() {
        return FileUtil.listFiles(gamesPath, "*" + GAME_SUFFIX).stream()
                .flatMap(this::readGameSafely)
                .toList();
    }

    @Override
    public List<Game> findByRoomId(UUID roomId) {
        return findAll().stream()
                .filter(game -> roomId.equals(game.getRoomId()))
                .toList();
    }

    @Override
    public void saveMove(Move move) {
        FileUtil.appendLine(moveFile(move.getGameId()), FileUtil.formatRecord(List.of(
                move.getGameId().toString(),
                move.getPlayerId().toString(),
                move.getSymbol().name(),
                Integer.toString(move.getLocation()),
                move.getDateSave().toString())));
    }

    @Override
    public List<Move> findMovesByGameId(UUID gameId) {
        Path file = moveFile(gameId);
        if (!Files.exists(file)) {
            return List.of();
        }
        return FileUtil.readLines(file).stream()
                .map(line -> readMove(file, line))
                .filter(move -> gameId.equals(move.getGameId()))
                .toList();
    }

    private Path gameFile(UUID gameId) {
        return gamesPath.resolve(gameId + GAME_SUFFIX);
    }

    private Path moveFile(UUID gameId) {
        return movesPath.resolve(gameId + ".txt");
    }

    private Stream<Game> readGameSafely(Path file) {
        try {
            String name = file.getFileName().toString();
            UUID id = UUID.fromString(name.substring(0, name.length() - GAME_SUFFIX.length()));
            return Stream.of(readGame(id, file));
        } catch (RuntimeException ex) {
            log.warn("Skipping unreadable game file {}", file, ex);
            return Stream.empty();
        }
    }

    private Game readGame(UUID id, Path file) {
        List<String> v = FileUtil.parseRecord(FileUtil.readText(file));
        if (v.size() != 10) {
            throw new IllegalStateException("Invalid game file: " + file);
        }
        Game game = new Game();
        game.setGameId(id);
        game.setRoomId(UUID.fromString(v.get(0)));
        game.setHostPlayerId(UUID.fromString(v.get(1)));
        game.setGuestPlayerId(UUID.fromString(v.get(2)));
        game.setGameStatus(GameStatus.valueOf(v.get(3)));
        game.setBoard(v.get(4));
        game.setNextSymbol("-".equals(v.get(5)) ? null : PlayerSymbol.valueOf(v.get(5)));
        game.setWinnerId(FileUtil.parseOptionalUuid(v.get(6)));
        game.setEndReason("-".equals(v.get(7)) ? null : EndReason.valueOf(v.get(7)));
        game.setCreatedAt(Instant.parse(v.get(8)));
        game.setEndedAt("-".equals(v.get(9)) ? null : Instant.parse(v.get(9)));
        return game;
    }

    private Move readMove(Path file, String line) {
        List<String> v = FileUtil.parseRecord(line);
        if (v.size() != 5) {
            throw new IllegalStateException("Invalid move file: " + file);
        }
        Move move = new Move();
        move.setGameId(UUID.fromString(v.get(0)));
        move.setPlayerId(UUID.fromString(v.get(1)));
        move.setSymbol(PlayerSymbol.valueOf(v.get(2)));
        move.setLocation(Integer.parseInt(v.get(3)));
        move.setDateSave(Instant.parse(v.get(4)));
        return move;
    }
}