package com.svi.training.tictactoe.repository.impl;

import com.svi.training.tictactoe.config.RecordsConfig;
import com.svi.training.tictactoe.entity.Room;
import com.svi.training.tictactoe.enums.RoomStatus;
import com.svi.training.tictactoe.repository.RoomRepository;
import com.svi.training.tictactoe.util.FileUtil;
import org.springframework.stereotype.Repository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Room file {@code <roomId>.txt}: one CSV line per game started in the room, columns
 * {@code roomKey,status,hostId,opponentId,gameId,dateCreated}. Room fields repeat on every
 * line; {@code -} means no opponent/game yet (a waiting room has a single line with gameId
 * {@code -}). The room id is the file name, so it is not stored again inside.
 */
@Repository
public class RoomRepositoryImpl implements RoomRepository {
    private static final Set<RoomStatus> ACTIVE_STATUSES = Set.of(
            RoomStatus.WAITING, RoomStatus.READY, RoomStatus.IN_GAME
    );
    private static final int FIELD_COUNT = 6;

    private final Path roomsPath;

    public RoomRepositoryImpl(RecordsConfig config) {
        this.roomsPath = config.getRoomsPath();
    }

    @Override
    public void save(Room room) {
        List<UUID> gameIds = room.getGameIds().isEmpty() ? Collections.singletonList(null) : room.getGameIds();
        List<String> lines = gameIds.stream()
                .map(gameId -> FileUtil.formatRecord(List.of(
                        room.getRoomKey(),
                        room.getRoomStatus().name(),
                        room.getHostPlayerId().toString(),
                        FileUtil.formatOptionalUuid(room.getGuestPlayerId()),
                        FileUtil.formatOptionalUuid(gameId),
                        room.getCreatedAt().toString()
                )))
                .toList();
        FileUtil.writeLines(fileOf(room.getRoomId()), lines);
    }

    @Override
    public Optional<Room> findActiveByPlayerId(UUID playerId) {
        return findAll().stream()
                .filter(room -> ACTIVE_STATUSES.contains(room.getRoomStatus()))
                .filter(room -> playerId.equals(room.getHostPlayerId()) || playerId.equals(room.getGuestPlayerId()))
                .findFirst();
    }

    @Override
    public Optional<Room> findById(UUID roomId) {
        Path file = fileOf(roomId);
        return Files.exists(file) ? Optional.of(readRoom(file)) : Optional.empty();
    }

    @Override
    public Optional<Room> findByRoomKey(String roomKey) {
        return findAll().stream().filter(room -> room.getRoomKey().equals(roomKey)).findFirst();
    }

    @Override
    public boolean existsByRoomKey(String roomKey) {
        return findAll().stream().anyMatch(room -> roomKey.equals(room.getRoomKey()));
    }

    private Path fileOf(UUID roomId) {
        return roomsPath.resolve(roomId + ".txt");
    }

    private List<Room> findAll() {
        return FileUtil.listFiles(roomsPath, "*.txt").stream()
                .map(this::readRoom)
                .toList();
    }

    private Room readRoom(Path file) {
        List<String> lines = FileUtil.readLines(file);
        if (lines.isEmpty()) {
            throw new IllegalStateException("Invalid room file: " + file);
        }
        Room room = new Room();
        room.setRoomId(roomIdOf(file));
        List<UUID> gameIds = new ArrayList<>();
        boolean firstLine = true;
        for (String line : lines) {
            List<String> values = FileUtil.parseRecord(line);
            if (values.size() != FIELD_COUNT) {
                throw new IllegalStateException("Invalid room file: " + file);
            }
            if (firstLine) {
                room.setRoomKey(values.get(0));
                room.setRoomStatus(RoomStatus.valueOf(values.get(1)));
                room.setHostPlayerId(UUID.fromString(values.get(2)));
                room.setGuestPlayerId(FileUtil.parseOptionalUuid(values.get(3)));
                room.setCreatedAt(Instant.parse(values.get(5)));
                firstLine = false;
            }
            UUID gameId = FileUtil.parseOptionalUuid(values.get(4));
            if (gameId != null) {
                gameIds.add(gameId);
            }
        }
        room.setGameIds(gameIds);
        return room;
    }

    private UUID roomIdOf(Path file) {
        String name = file.getFileName().toString();
        return UUID.fromString(name.substring(0, name.length() - ".txt".length()));
    }
}
