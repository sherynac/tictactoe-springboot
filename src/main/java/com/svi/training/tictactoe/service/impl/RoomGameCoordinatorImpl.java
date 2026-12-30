package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.request.game.EndGameRequest;
import com.svi.training.tictactoe.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe.dto.request.room.RematchRequest;
import com.svi.training.tictactoe.dto.response.room.RematchResponse;
import com.svi.training.tictactoe.dto.response.room.RematchNotification;
import com.svi.training.tictactoe.dto.response.game.EndGameResponse;
import com.svi.training.tictactoe.dto.response.game.GameInfoResponse;
import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.entity.Room;
import com.svi.training.tictactoe.enums.ErrorMessages;
import com.svi.training.tictactoe.enums.GameStatus;
import com.svi.training.tictactoe.enums.RoomStatus;
import com.svi.training.tictactoe.event.GameChangedEvent;
import com.svi.training.tictactoe.event.RematchRequestedEvent;
import com.svi.training.tictactoe.event.RoomGameStartedEvent;
import com.svi.training.tictactoe.exception.GameConflictException;
import com.svi.training.tictactoe.exception.RoomMembershipException;
import com.svi.training.tictactoe.exception.RoomConflictException;
import com.svi.training.tictactoe.mapper.GameMapper;
import com.svi.training.tictactoe.mapper.RoomMapper;
import com.svi.training.tictactoe.repository.RoomRepository;
import com.svi.training.tictactoe.service.RoomGameCoordinator;
import com.svi.training.tictactoe.service.GameService;
import com.svi.training.tictactoe.service.LifecycleLock;
import com.svi.training.tictactoe.event.GameMoveRejectedEvent;
import com.svi.training.tictactoe.event.RoomLobbyChangedEvent;
import com.svi.training.tictactoe.util.EntityUtil;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RoomGameCoordinatorImpl implements RoomGameCoordinator {
    private final RoomRepository rooms;
    private final GameService games;
    private final GameMapper mapper;
    private final ApplicationEventPublisher events;
    private final LifecycleLock lock;

    public RoomGameCoordinatorImpl(RoomRepository rooms, GameService games, GameMapper mapper,
                               ApplicationEventPublisher events, LifecycleLock lock) {
        this.rooms = rooms;
        this.games = games;
        this.mapper = mapper;
        this.events = events;
        this.lock = lock;
    }

    public Game startJoinedGame(Room room) {
        synchronized (lock) {
            if (room.getRoomStatus() != RoomStatus.WAITING || room.getGuestPlayerId() == null) {
                throw new RoomConflictException(ErrorMessages.ROOM_NOT_JOINABLE.getMessage());
            }
            return startNextGame(room);
        }
    }

    @Override
    public GameInfoResponse saveMove(UUID gameId, SaveMoveRequest request) {
        synchronized (lock) {
            Room room;
            try {
                room = currentRoom(gameId);
            } catch (GameConflictException ex) {
                Game game = games.getGame(gameId);
                events.publishEvent(new GameMoveRejectedEvent(game.getRoomId(), request.playerId(), ex.getMessage()));
                throw ex;
            }
            Game game = games.saveMove(gameId, request);
            updateAfterMove(room, game);
            return mapper.toGameInfoResponse(game);
        }
    }

    @Override
    public EndGameResponse endGame(UUID gameId, EndGameRequest request) {
        synchronized (lock) {
            Room room = currentRoom(gameId);
            Game game = games.endGame(gameId, request);
            updateAfterMove(room, game);
            return mapper.toEndGameResponse(game);
        }
    }

    @Override
    public RematchResponse rematch(UUID roomId, RematchRequest request) {
        synchronized (lock) {
            Room room = EntityUtil.getOrThrow(rooms.findById(roomId), ErrorMessages.ROOM_NOT_FOUND.getMessage());
            UUID player = request.playerId();
            if (!player.equals(room.getHostPlayerId()) && !player.equals(room.getGuestPlayerId())) {
                throw new RoomMembershipException(ErrorMessages.PLAYER_NOT_IN_ROOM.getMessage());
            }
            if (room.getRoomStatus() != RoomStatus.FINISHED || room.getCurrentGameId() == null
                    || !room.getCurrentGameId().equals(request.gameId())) {
                throw new RoomConflictException(ErrorMessages.REMATCH_REQUIRES_FINISHED.getMessage());
            }
            Game previous = games.getGame(room.getCurrentGameId());
            if (previous.getGameStatus() == GameStatus.IN_PROGRESS || room.getGuestPlayerId() == null) {
                throw new RoomConflictException(ErrorMessages.REMATCH_REQUIRES_PLAYERS.getMessage());
            }
            ensureAvailable(room.getHostPlayerId(), roomId);
            ensureAvailable(room.getGuestPlayerId(), roomId);
            if (room.getRematchRequestedBy() == null) {
                room.setRematchRequestedBy(player);
                rooms.save(room);
                events.publishEvent(new RematchRequestedEvent(roomId, new RematchNotification(request.gameId(), player)));
                return new RematchResponse(false, player, null);
            }
            if (room.getRematchRequestedBy().equals(player)) {
                return new RematchResponse(false, player, null);
            }
            Game game = startNextGame(room);
            return new RematchResponse(true, null, mapper.toGameInfoResponse(game));
        }
    }

    private void ensureAvailable(UUID playerId, UUID roomId) {
        if (rooms.findActiveByPlayerId(playerId).filter(room -> !room.getRoomId().equals(roomId)).isPresent()) {
            throw new RoomConflictException(ErrorMessages.PLAYER_HAS_ACTIVE_ROOM.getMessage());
        }
    }

    private Game startNextGame(Room room) {
        Game game = games.startGame(room.getRoomId(), room.getHostPlayerId(), room.getGuestPlayerId());
        room.addGameId(game.getGameId());
        room.setRematchRequestedBy(null);
        room.setRoomStatus(RoomStatus.IN_GAME);
        rooms.save(room);
        events.publishEvent(new RoomGameStartedEvent(room.getRoomId(), mapper.toGameInfoResponse(game)));
        events.publishEvent(new RoomLobbyChangedEvent(RoomMapper.toLobbyRooms(rooms.findAll())));
        return game;
    }

    private Room currentRoom(UUID gameId) {
        Game game = games.getGame(gameId);
        Room room = EntityUtil.getOrThrow(rooms.findById(game.getRoomId()), ErrorMessages.ROOM_NOT_FOUND.getMessage());
        if (!gameId.equals(room.getCurrentGameId()) || room.getRoomStatus() != RoomStatus.IN_GAME) {
            throw new GameConflictException(ErrorMessages.GAME_ALREADY_ENDED.getMessage());
        }
        return room;
    }

    private void updateAfterMove(Room room, Game game) {
        if (game.getGameStatus() != GameStatus.IN_PROGRESS) {
            room.setRoomStatus(RoomStatus.FINISHED);
            rooms.save(room);
            events.publishEvent(new RoomLobbyChangedEvent(RoomMapper.toLobbyRooms(rooms.findAll())));
        }
        events.publishEvent(new GameChangedEvent(room.getRoomId(), mapper.toGameInfoResponse(game)));
    }
}
