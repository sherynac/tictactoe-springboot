package com.svi.training.tictactoe.repository.impl;

import com.svi.training.tictactoe.config.RecordsConfig;
import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.enums.GameStatus;
import com.svi.training.tictactoe.enums.PlayerSymbol;
import com.svi.training.tictactoe.repository.GameRepository;
import com.svi.training.tictactoe.util.FileUtil;
import org.springframework.stereotype.Repository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class GameRepositoryImpl implements GameRepository {
    private final Path gamesPath;

    public GameRepositoryImpl(RecordsConfig config) {
        gamesPath = config.getGamesPath();
    }

    @Override
    public void save(Game game) {
        FileUtil.writeText(fileOf(game.getGameId()), FileUtil.formatRecord(List.of(
                game.getGameId().toString(), game.getRoomId().toString(),
                game.getHostPlayerId().toString(), FileUtil.formatOptionalUuid(game.getGuestPlayerId()),
                game.getGameStatus().name(), game.getBoard(),
                game.getNextSymbol() != null ? game.getNextSymbol().name() : "-"
        )));
    }

    @Override
    public Optional<Game> findById(UUID gameId) {
        Path file = fileOf(gameId);
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        List<String> values = FileUtil.parseRecord(FileUtil.readText(file));
        if (values.size() != 7 || values.get(5).length() != 9) {
            throw new IllegalStateException("Invalid game info file: " + file);
        }
        Game game = new Game();
        game.setGameId(UUID.fromString(values.get(0)));
        game.setRoomId(UUID.fromString(values.get(1)));
        game.setHostPlayerId(UUID.fromString(values.get(2)));
        game.setGuestPlayerId(FileUtil.parseOptionalUuid(values.get(3)));
        game.setGameStatus(GameStatus.valueOf(values.get(4)));
        game.setBoard(values.get(5));
        game.setNextSymbol("-".equals(values.get(6)) ? null : PlayerSymbol.valueOf(values.get(6)));
        return Optional.of(game);
    }

    private Path fileOf(UUID gameId) {
        return gamesPath.resolve(gameId + ".txt");
    }
}
