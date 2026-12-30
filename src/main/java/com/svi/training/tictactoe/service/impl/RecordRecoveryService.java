package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.entity.GameParticipants;
import com.svi.training.tictactoe.enums.GameStatus;
import com.svi.training.tictactoe.enums.RoomStatus;
import com.svi.training.tictactoe.entity.Room;
import com.svi.training.tictactoe.repository.GameRepository;
import com.svi.training.tictactoe.repository.RoomRepository;
import com.svi.training.tictactoe.service.GameService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RecordRecoveryService {
    private static final Logger log = LoggerFactory.getLogger(RecordRecoveryService.class);

    private final RoomRepository rooms;
    private final GameRepository games;
    private final GameService gameService;

    public RecordRecoveryService(RoomRepository rooms, GameRepository games, GameService gameService) {
        this.rooms = rooms;
        this.games = games;
        this.gameService = gameService;
    }

    @PostConstruct
    public void initialize() {
        for (Room room : rooms.findAll()) {
            try {
                migrateGameMetadata(room);
                reconcileRoom(room);
            } catch (RuntimeException ex) {
                log.warn("Could not reconcile room {}: {}", room.getRoomId(), ex.getMessage());
            }
        }
    }

    private void migrateGameMetadata(Room room) {
        if (room.getGuestPlayerId() == null) {
            return;
        }
        for (UUID gameId : room.getGameIds()) {
            var existing = games.findParticipants(gameId);
            if (existing.isEmpty()) {
                games.saveParticipants(new GameParticipants(gameId, room.getRoomId(),
                        room.getHostPlayerId(), room.getGuestPlayerId(), room.getCreatedAt()));
            } else if (existing.get().createdAt() == null) {
                var participants = existing.get();
                var moves = games.findByGameId(gameId);
                var createdAt = moves.isEmpty() ? room.getCreatedAt() : moves.getFirst().getDateSave();
                if (createdAt != null) {
                    games.saveParticipants(new GameParticipants(gameId, participants.roomId(),
                            participants.hostPlayerId(), participants.guestPlayerId(), createdAt));
                }
            }
        }
    }

    private void reconcileRoom(Room room) {
        if (room.getRoomStatus() != RoomStatus.IN_GAME || room.getCurrentGameId() == null) {
            return;
        }
        if (gameService.getGame(room.getCurrentGameId()).getGameStatus() != GameStatus.IN_PROGRESS) {
            room.setRoomStatus(RoomStatus.FINISHED);
            rooms.save(room);
            log.info("Reconciled finished room {}", room.getRoomId());
        }
    }
}
