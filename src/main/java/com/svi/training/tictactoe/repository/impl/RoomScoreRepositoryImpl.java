package com.svi.training.tictactoe.repository.impl;

import com.svi.training.tictactoe.config.RecordsConfig;
import com.svi.training.tictactoe.entity.RoomScore;
import com.svi.training.tictactoe.repository.RoomScoreRepository;
import com.svi.training.tictactoe.util.FileUtil;
import org.springframework.stereotype.Repository;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class RoomScoreRepositoryImpl implements RoomScoreRepository {
    private final Path path;

    public RoomScoreRepositoryImpl(RecordsConfig config) { path = config.getScoresPath(); }

    @Override
    public void save(RoomScore score) {
        FileUtil.writeText(file(score.getRoomId()), FileUtil.formatRecord(List.of(
                Integer.toString(score.getHostWins()), Integer.toString(score.getGuestWins()),
                Integer.toString(score.getDraws()))));
    }

    @Override
    public Optional<RoomScore> findByRoomId(UUID roomId) {
        Path file = file(roomId);
        if (!Files.exists(file)) return Optional.empty();
        List<String> v = FileUtil.parseRecord(FileUtil.readText(file));
        if (v.size() != 3) throw new IllegalStateException("Invalid score file: " + file);
        RoomScore score = new RoomScore();
        score.setRoomId(roomId);
        score.setHostWins(Integer.parseInt(v.get(0)));
        score.setGuestWins(Integer.parseInt(v.get(1)));
        score.setDraws(Integer.parseInt(v.get(2)));
        return Optional.of(score);
    }

    private Path file(UUID id) { return path.resolve(id + "_score.txt"); }
}
