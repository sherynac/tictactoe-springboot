package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.request.room.CreateRoomRequest;
import com.svi.training.tictactoe.dto.request.room.JoinRoomRequest;
import com.svi.training.tictactoe.dto.response.room.CreateRoomResponse;
import com.svi.training.tictactoe.dto.response.room.JoinRoomResponse;
import com.svi.training.tictactoe.dto.response.room.WatchRoomResponse;
import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.entity.Room;
import com.svi.training.tictactoe.enums.ErrorMessages;
import com.svi.training.tictactoe.enums.PlayerSymbol;
import com.svi.training.tictactoe.enums.RoomStatus;
import com.svi.training.tictactoe.event.RoomGameStartedEvent;
import com.svi.training.tictactoe.exception.ResourceNotFoundException;
import com.svi.training.tictactoe.exception.RoomConflictException;
import com.svi.training.tictactoe.exception.RoomFullException;
import com.svi.training.tictactoe.mapper.GameMapper;
import com.svi.training.tictactoe.mapper.RoomMapper;
import com.svi.training.tictactoe.repository.PlayerRepository;
import com.svi.training.tictactoe.repository.RoomRepository;
import com.svi.training.tictactoe.service.GameService;
import com.svi.training.tictactoe.service.RoomService;
import com.svi.training.tictactoe.util.EntityUtil;
import com.svi.training.tictactoe.util.RoomKeyGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class RoomServiceImpl implements RoomService {
    private static final Logger log = LoggerFactory.getLogger(RoomServiceImpl.class);

    private final RoomRepository roomRepository;
    private final PlayerRepository playerRepository;
    private final RoomMapper roomMapper;
    private final GameService gameService;
    private final GameMapper gameMapper;
    private final ApplicationEventPublisher eventPublisher;

    public RoomServiceImpl(RoomRepository roomRepository, PlayerRepository playerRepository, RoomMapper roomMapper,
                           GameService gameService, GameMapper gameMapper, ApplicationEventPublisher eventPublisher) {
        this.roomRepository = roomRepository;
        this.playerRepository = playerRepository;
        this.roomMapper = roomMapper;
        this.gameService = gameService;
        this.gameMapper = gameMapper;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public synchronized CreateRoomResponse createRoom(CreateRoomRequest request) {
        UUID hostPlayerId = request.getHostPlayerId();

        EntityUtil.getOrThrow(playerRepository.findById(hostPlayerId), ErrorMessages.PLAYER_NOT_FOUND.getMessage());

        if (roomRepository.findActiveByPlayerId(hostPlayerId).isPresent()) {
            throw new RoomConflictException(ErrorMessages.PLAYER_HAS_ACTIVE_ROOM.getMessage());
        }

        String roomKey;
        do {
            roomKey = RoomKeyGenerator.generate();
        } while (roomRepository.existsByRoomKey(roomKey));

        Room room = roomMapper.toEntity(hostPlayerId, roomKey);
        roomRepository.save(room);
        log.info("Room created roomId={} hostPlayerId={}", room.getRoomId(), hostPlayerId);
        return roomMapper.toCreateRoomResponse(room, PlayerSymbol.X);
    }

    @Override
    public synchronized JoinRoomResponse joinRoom(String roomKey, JoinRoomRequest request) {
        Room room = findRoomByKey(roomKey);
        UUID playerId = request.playerId();
        EntityUtil.getOrThrow(playerRepository.findById(playerId),
                ErrorMessages.PLAYER_NOT_FOUND.getMessage());

        if (room.getRoomStatus() == RoomStatus.IN_GAME) {
            // Rejoining the running game returns the existing game and the player's symbol.
            if (playerId.equals(room.getHostPlayerId())) {
                return rejoinResponse(room, PlayerSymbol.X);
            }
            if (playerId.equals(room.getGuestPlayerId())) {
                return rejoinResponse(room, PlayerSymbol.O);
            }
            throw new RoomConflictException(ErrorMessages.ROOM_IN_GAME.getMessage());
        }
        if (room.getRoomStatus() != RoomStatus.WAITING) {
            throw new RoomConflictException(ErrorMessages.ROOM_NOT_JOINABLE.getMessage());
        }
        if (playerId.equals(room.getHostPlayerId())) {
            throw new RoomConflictException(ErrorMessages.ALREADY_IN_ROOM.getMessage());
        }
        if (room.getGuestPlayerId() != null) {
            throw new RoomFullException(ErrorMessages.ROOM_FULL.getMessage());
        }
        Optional<Room> activeRoom = roomRepository.findActiveByPlayerId(playerId);
        if (activeRoom.isPresent() && !activeRoom.get().getRoomId().equals(room.getRoomId())) {
            throw new RoomConflictException(ErrorMessages.PLAYER_HAS_ACTIVE_ROOM.getMessage());
        }

        room.setGuestPlayerId(playerId);
        Game game = gameService.startGame(room);
        room.addGameId(game.getGameId());
        room.setRoomStatus(RoomStatus.IN_GAME);
        roomRepository.save(room);
        eventPublisher.publishEvent(new RoomGameStartedEvent(room.getRoomId(), gameMapper.toGameInfoResponse(game)));
        log.info("Player joined room roomId={} guestPlayerId={} gameId={}", room.getRoomId(), playerId, game.getGameId());
        return roomMapper.toJoinRoomResponse(room, gameMapper.toGameInfoResponse(game), PlayerSymbol.O);
    }

    @Override
    public WatchRoomResponse watchRoom(String roomKey) {
        Room room = findRoomByKey(roomKey);
        if (room.getRoomStatus() != RoomStatus.IN_GAME) {
            throw new RoomConflictException(ErrorMessages.ROOM_NOT_IN_GAME.getMessage());
        }
        return roomMapper.toWatchRoomResponse(room,
                gameMapper.toGameInfoResponse(gameService.getGame(room.getCurrentGameId())));
    }

    // Guests/spectators only know the code the host shows them, never the internal roomId.
    private Room findRoomByKey(String roomKey) {
        return EntityUtil.getOrThrow(
                roomRepository.findByRoomKey(RoomKeyGenerator.normalize(roomKey)),
                ErrorMessages.ROOM_NOT_FOUND.getMessage());
    }

    private JoinRoomResponse rejoinResponse(Room room, PlayerSymbol symbol) {
        return roomMapper.toJoinRoomResponse(room,
                gameMapper.toGameInfoResponse(gameService.getGame(room.getCurrentGameId())), symbol);
    }
}
