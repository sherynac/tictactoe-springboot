package com.svi.training.tictactoe.repository.impl;

import com.svi.training.tictactoe.config.RecordsConfig;
import com.svi.training.tictactoe.entity.Room;
import com.svi.training.tictactoe.enums.RoomStatus;
import com.svi.training.tictactoe.repository.RoomRepository;
import com.svi.training.tictactoe.util.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public class RoomRepositoryImpl implements RoomRepository {
    private static final Logger log = LoggerFactory.getLogger(RoomRepositoryImpl.class);
    private static final Set<RoomStatus> ACTIVE = Set.of(RoomStatus.WAITING, RoomStatus.IN_GAME);
    private final Path path;

    public RoomRepositoryImpl(RecordsConfig config) { path = config.getRoomsPath(); }

    @Override
    public void save(Room room) {
        FileUtil.writeText(file(room.getRoomId()), FileUtil.formatRecord(List.of(
                room.getRoomKey(), room.getRoomStatus().name(), room.getHostPlayerId().toString(),
                FileUtil.formatOptionalUuid(room.getGuestPlayerId()), FileUtil.formatOptionalUuid(room.getCurrentGameId()),
                FileUtil.formatOptionalUuid(room.getRematchRequestedBy()), room.getCreatedAt().toString())));
    }

    @Override
    public Optional<Room> findById(UUID id) {
        return Files.exists(file(id)) ? Optional.of(read(file(id))) : Optional.empty();
    }

    @Override
    public List<Room> findAll() {
        return FileUtil.listFiles(path, "*.txt").stream().flatMap(file -> {
            try { return Optional.of(read(file)).stream(); }
            catch (RuntimeException ex) {
                log.warn("Skipping unreadable room file {}", file, ex);
                return java.util.stream.Stream.<Room>empty();
            }
        }).toList();
    }

    @Override
    public Optional<Room> findActiveByPlayerId(UUID id) {
        return findAll().stream()
                .filter(r -> ACTIVE.contains(r.getRoomStatus()) &&
                (id.equals(r.getHostPlayerId()) || id.equals(r.getGuestPlayerId())))
                .findFirst();
    }

    @Override
    public Optional<Room> findByRoomKey(String key) {
        return findAll().stream()
                .filter(r -> key.equals(r.getRoomKey())).findFirst();
    }

    @Override
    public boolean existsByRoomKey(String key) {
        return findByRoomKey(key).isPresent();
    }

    private Path file(UUID id) { return path.resolve(id + ".txt"); }

    private Room read(Path file) {
        List<String> v = FileUtil.parseRecord(FileUtil.readText(file));
        if (v.size() != 7) throw new IllegalStateException("Invalid room file: " + file);
        String name = file.getFileName().toString();
        Room room = new Room();
        room.setRoomId(UUID.fromString(name.substring(0, name.length() - 4)));
        room.setRoomKey(v.get(0));
        room.setRoomStatus(RoomStatus.valueOf(v.get(1)));
        room.setHostPlayerId(UUID.fromString(v.get(2)));
        room.setGuestPlayerId(FileUtil.parseOptionalUuid(v.get(3)));
        room.setCurrentGameId(FileUtil.parseOptionalUuid(v.get(4)));
        room.setRematchRequestedBy(FileUtil.parseOptionalUuid(v.get(5)));
        room.setCreatedAt(Instant.parse(v.get(6)));
        return room;
    }
}
