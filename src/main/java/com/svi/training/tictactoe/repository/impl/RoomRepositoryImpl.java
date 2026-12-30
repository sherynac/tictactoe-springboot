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
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Repository
public class RoomRepositoryImpl implements RoomRepository {
    private static final Set<RoomStatus> ACTIVE_STATUSES = Set.of(
            RoomStatus.WAITING, RoomStatus.READY, RoomStatus.IN_GAME
    );
    private static final int FIELD_COUNT = 6;
    private static final String FILE_EXTENSION = ".txt";

    private final Path roomsPath;

    public RoomRepositoryImpl(RecordsConfig config) {
        this.roomsPath = config.getRoomsPath();
    }

    @Override
    public void save(Room room) {
        List<UUID> gameIds = room.getGameIds().isEmpty()
                ? Collections.singletonList(null)
                : room.getGameIds();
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
        return findFirst(room -> ACTIVE_STATUSES.contains(room.getRoomStatus())
                && (playerId.equals(room.getHostPlayerId())
                || playerId.equals(room.getGuestPlayerId())));
    }

    @Override
    public Optional<Room> findById(UUID roomId) {
        Path file = fileOf(roomId);
        return Files.exists(file) ? Optional.of(readRoom(file)) : Optional.empty();
    }

    @Override
    public Optional<Room> findByRoomKey(String roomKey) {
        return findFirst(room -> room.getRoomKey().equals(roomKey));
    }

    @Override
    public Optional<Room> findByGameId(UUID gameId) {
        return findFirst(room -> room.getGameIds().contains(gameId));
    }

    @Override
    public boolean existsByRoomKey(String roomKey) {
        return findByRoomKey(roomKey).isPresent();
    }

    private Optional<Room> findFirst(Predicate<Room> condition) {
        return findAll().stream().filter(condition).findFirst();
    }

    private List<Room> findAll() {
        return FileUtil.listFiles(roomsPath, "*" + FILE_EXTENSION).stream()
                .map(this::readRoom)
                .toList();
    }

    private Room readRoom(Path file) {
        List<List<String>> records = FileUtil.readLines(file).stream()
                .map(FileUtil::parseRecord)
                .toList();

        if (records.isEmpty()
                || records.stream().anyMatch(values -> values.size() != FIELD_COUNT)) {
            throw new IllegalStateException("Invalid room file: " + file);
        }

        List<String> first = records.getFirst();

        Room room = new Room();
        room.setRoomId(roomIdOf(file));
        room.setRoomKey(first.get(0));
        room.setRoomStatus(RoomStatus.valueOf(first.get(1)));
        room.setHostPlayerId(UUID.fromString(first.get(2)));
        room.setGuestPlayerId(FileUtil.parseOptionalUuid(first.get(3)));
        room.setCreatedAt(Instant.parse(first.get(5)));
        room.setGameIds(records.stream()
                .map(values -> FileUtil.parseOptionalUuid(values.get(4)))
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(ArrayList::new)));

        return room;
    }

    private Path fileOf(UUID roomId) {
        return roomsPath.resolve(roomId + FILE_EXTENSION);
    }

    private UUID roomIdOf(Path file) {
        String name = file.getFileName().toString();
        return UUID.fromString(name.substring(0, name.length() - FILE_EXTENSION.length()));
    }
}