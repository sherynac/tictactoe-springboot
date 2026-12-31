package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.request.room.CreateRoomRequest;
import com.svi.training.tictactoe.dto.request.room.JoinRoomRequest;
import com.svi.training.tictactoe.dto.request.room.LeaveRoomRequest;
import com.svi.training.tictactoe.dto.response.room.RoomLookupResponse;
import com.svi.training.tictactoe.event.RoomPlayerLeftEvent;
import com.svi.training.tictactoe.exception.RoomMembershipException;
import com.svi.training.tictactoe.dto.response.room.CreateRoomResponse;
import com.svi.training.tictactoe.dto.response.room.JoinRoomResponse;
import com.svi.training.tictactoe.dto.response.room.WatchRoomResponse;
import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.entity.Room;
import com.svi.training.tictactoe.enums.ErrorMessages;
import com.svi.training.tictactoe.enums.PlayerSymbol;
import com.svi.training.tictactoe.enums.PlayerStatus;
import com.svi.training.tictactoe.enums.RoomStatus;
import com.svi.training.tictactoe.exception.RoomConflictException;
import com.svi.training.tictactoe.exception.RoomFullException;
import com.svi.training.tictactoe.mapper.GameMapper;
import com.svi.training.tictactoe.mapper.RoomMapper;
import com.svi.training.tictactoe.repository.PlayerRepository;
import com.svi.training.tictactoe.repository.RoomRepository;
import com.svi.training.tictactoe.service.GameService;
import com.svi.training.tictactoe.service.RoomGameCoordinator;
import com.svi.training.tictactoe.service.LifecycleLock;
import com.svi.training.tictactoe.service.ScoreService;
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
    private final RoomGameCoordinator coordinator;
    private final ScoreService scoreService;
    private final LifecycleLock lock;
    private final ApplicationEventPublisher events;

    public RoomServiceImpl(RoomRepository roomRepository, PlayerRepository playerRepository,
                           RoomMapper roomMapper, GameMapper gameMapper,
                           GameService gameService, ScoreService scoreService,
                           RoomGameCoordinator coordinator, LifecycleLock lock,
                           ApplicationEventPublisher events) {
        this.roomRepository = roomRepository;
        this.playerRepository = playerRepository;
        this.gameMapper = gameMapper;
        this.roomMapper = roomMapper;
        this.scoreService = scoreService;
        this.gameService = gameService;
        this.coordinator = coordinator;
        this.lock = lock;
        this.events = events;
    }

    @Override
    public CreateRoomResponse createRoom(CreateRoomRequest request) {
        synchronized (lock) {
            UUID hostPlayerId = request.hostPlayerId();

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
            scoreService.updateScore(room.getRoomId());
            playerRepository.updateRoom(hostPlayerId, room.getRoomId(), PlayerStatus.IN_ROOM);

            log.info("Room created roomId={} hostPlayerId={}", room.getRoomId(), hostPlayerId);

            return roomMapper.toCreateRoomResponse(room, PlayerSymbol.X);
        }
    }

    @Override
    public RoomLookupResponse findRoom(String roomKey) {
        synchronized (lock) {
            Room room = EntityUtil.getOrThrow(
                    roomRepository.findByRoomKey(RoomKeyGenerator.normalize(roomKey)),
                    ErrorMessages.ROOM_NOT_FOUND.getMessage());
            return new RoomLookupResponse(room.getRoomId());
        }
    }

    @Override
    public void leaveRoom(UUID roomId, LeaveRoomRequest request) {
        synchronized (lock) {
            Room room = findRoomById(roomId);
            UUID playerId = request.playerId();

            if (!playerId.equals(room.getHostPlayerId()) && !playerId.equals(room.getGuestPlayerId())) {
                throw new RoomMembershipException(ErrorMessages.PLAYER_NOT_IN_ROOM.getMessage());
            }

            if (room.getRoomStatus() == RoomStatus.CLOSED) {
                playerRepository.findById(playerId)
                        .filter(player -> roomId.equals(player.getCurrentRoomId()))
                        .ifPresent(player -> playerRepository.updateRoom(
                                playerId,
                                null,
                                PlayerStatus.AVAILABLE
                        ));

                return;
            }

            if (room.getRoomStatus() != RoomStatus.WAITING && room.getRoomStatus() != RoomStatus.FINISHED) {
                throw new RoomConflictException(ErrorMessages.ROOM_CANNOT_LEAVE.getMessage());
            }

            room.setRoomStatus(RoomStatus.CLOSED);
            room.setRematchRequestedBy(null);
            roomRepository.save(room);

            playerRepository.findById(playerId)
                    .filter(player -> roomId.equals(player.getCurrentRoomId()))
                    .ifPresent(player -> playerRepository.updateRoom(
                            playerId,
                            null,
                            PlayerStatus.AVAILABLE
                    ));

            events.publishEvent(new RoomPlayerLeftEvent(roomId, playerId));
        }
    }

    @Override
    public JoinRoomResponse joinRoom(UUID roomId, JoinRoomRequest request) {
        synchronized (lock) {
            Room room = findRoomById(roomId);
            UUID playerId = request.playerId();
            EntityUtil.getOrThrow(playerRepository.findById(playerId), ErrorMessages.PLAYER_NOT_FOUND.getMessage());

            if (room.getRoomStatus() == RoomStatus.IN_GAME) {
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
            Game game = coordinator.startJoinedGame(room);

            log.info("Player joined room roomId={} guestPlayerId={} gameId={}", room.getRoomId(), playerId, game.getGameId());

            return roomMapper.toJoinRoomResponse(room, gameMapper.toGameInfoResponse(game), PlayerSymbol.O);
        }
    }

    @Override
    public WatchRoomResponse watchRoom(UUID roomId) {
        synchronized (lock) {
            Room room = findRoomById(roomId);

            if (room.getRoomStatus() != RoomStatus.IN_GAME && room.getRoomStatus() != RoomStatus.FINISHED) {
                throw new RoomConflictException(ErrorMessages.ROOM_NOT_IN_GAME.getMessage());
            }

            Game game = gameService.getGame(room.getCurrentGameId());

            return roomMapper.toWatchRoomResponse(room, gameMapper.toGameInfoResponse(game));
        }
    }

    private Room findRoomById(UUID roomId) {
        return EntityUtil.getOrThrow(roomRepository.findById(roomId),
                ErrorMessages.ROOM_NOT_FOUND.getMessage());
    }

    private JoinRoomResponse rejoinResponse(Room room, PlayerSymbol symbol) {
        return roomMapper.toJoinRoomResponse(room,
                gameMapper.toGameInfoResponse(gameService.getGame(room.getCurrentGameId())), symbol);
    }
}