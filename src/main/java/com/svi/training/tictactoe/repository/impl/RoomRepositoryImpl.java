package com.svi.training.tictactoe.repository.impl;

import com.svi.training.tictactoe.config.RecordsConfig;
import com.svi.training.tictactoe.entity.Room;
import com.svi.training.tictactoe.enums.RoomStatus;
import com.svi.training.tictactoe.repository.RoomRepository;
import com.svi.training.tictactoe.util.FileUtils;
import com.svi.training.tictactoe.util.CsvUtils;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public class RoomRepositoryImpl implements RoomRepository {
    private static final Set<String> ACTIVE_STATUSES = Set.of(
            RoomStatus.WAITING.name(), RoomStatus.READY.name(), RoomStatus.IN_GAME.name()
    );

    private final Path roomsPath;

    public RoomRepositoryImpl(RecordsConfig config) {
        this.roomsPath = config.getRoomsPath();
    }

    @Override
    public void save(Room room) {
        Path file = roomsPath.resolve(room.getRoomId() + "_info.txt");
        FileUtils.writeText(file, CsvUtils.formatRecord(List.of(
                room.getRoomId().toString(),
                room.getRoomKey(),
                room.getRoomStatus(),
                room.getHostPlayerId().toString(),
                room.getGuestPlayerId() != null ? room.getGuestPlayerId().toString() : "-",
                room.getCurrentGameId() != null ? room.getCurrentGameId().toString() : "-",
                Integer.toString(room.getPlayerCount()),
                room.getCreatedAt().toString(),
                room.getUpdatedAt().toString()
        )));
    }

    @Override
    public Optional<Room> findActiveByPlayerId(UUID playerId) {
        return findAll().stream()
                .filter(room -> ACTIVE_STATUSES.contains(room.getRoomStatus()))
                .filter(room -> playerId.equals(room.getHostPlayerId()) || playerId.equals(room.getGuestPlayerId()))
                .findFirst();
    }

    @Override
    public boolean existsByRoomKey(String roomKey) {
        return findAll().stream().anyMatch(room -> roomKey.equals(room.getRoomKey()));
    }

    private List<Room> findAll() {
        return FileUtils.listFiles(roomsPath, "*_info.txt").stream()
                .map(this::readRoomInfo)
                .toList();
    }

    private Room readRoomInfo(Path file) {
        List<String> values = CsvUtils.parseRecord(FileUtils.readText(file));
        if (values.size() != 9) {
            throw new IllegalStateException("Invalid room info file: " + file);
        }
        Room room = new Room();
        room.setRoomId(UUID.fromString(values.get(0)));
        room.setRoomKey(values.get(1));
        room.setRoomStatus(RoomStatus.valueOf(values.get(2)).name());
        room.setHostPlayerId(UUID.fromString(values.get(3)));
        room.setGuestPlayerId(parseOptionalId(values.get(4)));
        room.setCurrentGameId(parseOptionalId(values.get(5)));
        room.setPlayerCount(Integer.parseInt(values.get(6)));
        room.setCreatedAt(Instant.parse(values.get(7)));
        room.setUpdatedAt(Instant.parse(values.get(8)));
        return room;
    }

    private UUID parseOptionalId(String value) {
        return "-".equals(value) ? null : UUID.fromString(value);
    }
}
