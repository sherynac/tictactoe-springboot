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
import com.svi.training.tictactoe.repository.RoomRepository;
import com.svi.training.tictactoe.repository.PlayerRepository;
import com.svi.training.tictactoe.enums.PlayerStatus;
import com.svi.training.tictactoe.service.RoomGameCoordinator;
import com.svi.training.tictactoe.service.GameService;
import com.svi.training.tictactoe.service.LifecycleLock;
import com.svi.training.tictactoe.service.ScoreService;
import com.svi.training.tictactoe.event.GameMoveRejectedEvent;
import com.svi.training.tictactoe.util.EntityUtil;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RoomGameCoordinatorImpl implements RoomGameCoordinator {
    private final RoomRepository roomRepository;
    private final PlayerRepository playerRepository;
    private final ScoreService scoreService;
    private final GameService gameService;
    private final GameMapper gameMapper;
    private final ApplicationEventPublisher events;
    private final LifecycleLock lock;

    public RoomGameCoordinatorImpl(RoomRepository roomRepository, PlayerRepository playerRepository,
                                   GameService gameService, ScoreService scoreService,
                                   GameMapper gameMapper, ApplicationEventPublisher events,
                                   LifecycleLock lock) {
        this.roomRepository = roomRepository;
        this.playerRepository = playerRepository;
        this.gameService = gameService;
        this.scoreService = scoreService;
        this.gameMapper = gameMapper;
        this.events = events;
        this.lock = lock;
    }

    @Override
    public Game startJoinedGame(Room room) {
        synchronized (lock) {
            if (room.getRoomStatus() != RoomStatus.WAITING || room.getGuestPlayerId() == null) {
                throw new RoomConflictException(ErrorMessages.ROOM_NOT_JOINABLE.getMessage());
            }
            return startNextGame(room);
        }
    }

    @Override
    public GameInfoResponse saveMove(SaveMoveRequest request) {
        synchronized (lock) {
            Room room;

            try {
                room = currentRoom(request.gameId());
            } catch (GameConflictException ex) {
                Game game = gameService.getGame(request.gameId());
                events.publishEvent(new GameMoveRejectedEvent(game.getRoomId(), request.playerId(), ex.getMessage()));
                throw ex;
            }

            Game game = gameService.saveMove(request.gameId(), request);
            updateAfterMove(room, game);

            return gameMapper.toGameInfoResponse(game);
        }
    }

    @Override
    public EndGameResponse endGame(EndGameRequest request) {
        synchronized (lock) {
            Room room = currentRoom(request.gameId());

            Game game = gameService.endGame(request.gameId(), request);
            updateAfterMove(room, game);

            return gameMapper.toEndGameResponse(game);
        }
    }

    @Override
    public RematchResponse rematch(UUID roomId, RematchRequest request) {
        synchronized (lock) {
            Room room = EntityUtil.getOrThrow(roomRepository.findById(roomId), ErrorMessages.ROOM_NOT_FOUND.getMessage());
            UUID player = request.playerId();

            if (!player.equals(room.getHostPlayerId()) && !player.equals(room.getGuestPlayerId())) {
                throw new RoomMembershipException(ErrorMessages.PLAYER_NOT_IN_ROOM.getMessage());
            }

            if (room.getRoomStatus() != RoomStatus.FINISHED || room.getCurrentGameId() == null
                    || !room.getCurrentGameId().equals(request.gameId())) {
                throw new RoomConflictException(ErrorMessages.REMATCH_REQUIRES_FINISHED.getMessage());
            }

            Game previous = gameService.getGame(room.getCurrentGameId());

            if (previous.getGameStatus() == GameStatus.IN_PROGRESS || room.getGuestPlayerId() == null) {
                throw new RoomConflictException(ErrorMessages.REMATCH_REQUIRES_PLAYERS.getMessage());
            }

            ensureAvailable(room.getHostPlayerId(), roomId);
            ensureAvailable(room.getGuestPlayerId(), roomId);

            if (room.getRematchRequestedBy() == null) {
                room.setRematchRequestedBy(player);
                roomRepository.save(room);
                events.publishEvent(new RematchRequestedEvent(roomId, new RematchNotification(request.gameId(), player)));
            }

            if (player.equals(room.getRematchRequestedBy())) {
                return new RematchResponse(false, player, null);
            }

            Game game = startNextGame(room);
            return new RematchResponse(true, null, gameMapper.toGameInfoResponse(game));
        }
    }

    private void ensureAvailable(UUID playerId, UUID roomId) {
        if (roomRepository.findActiveByPlayerId(playerId).filter(room -> !room.getRoomId().equals(roomId)).isPresent()) {
            throw new RoomConflictException(ErrorMessages.PLAYER_HAS_ACTIVE_ROOM.getMessage());
        }
    }

    private Game startNextGame(Room room) {
        Game game = gameService.startGame(room.getRoomId(), room.getHostPlayerId(), room.getGuestPlayerId());
        room.setCurrentGameId(game.getGameId());
        room.setRematchRequestedBy(null);
        room.setRoomStatus(RoomStatus.IN_GAME);

        roomRepository.save(room);
        updatePlayers(room, room.getRoomId(), PlayerStatus.IN_GAME);

        events.publishEvent(new RoomGameStartedEvent(room.getRoomId(), gameMapper.toGameInfoResponse(game)));
        return game;
    }

    private Room currentRoom(UUID gameId) {
        Game game = gameService.getGame(gameId);
        Room room = EntityUtil.getOrThrow(roomRepository.findById(game.getRoomId()), ErrorMessages.ROOM_NOT_FOUND.getMessage());

        if (!gameId.equals(room.getCurrentGameId()) || room.getRoomStatus() != RoomStatus.IN_GAME) {
            throw new GameConflictException(ErrorMessages.GAME_ALREADY_ENDED.getMessage());
        }

        return room;
    }

    private void updateAfterMove(Room room, Game game) {
        if (game.getGameStatus() != GameStatus.IN_PROGRESS) {
            room.setRoomStatus(RoomStatus.FINISHED);
            roomRepository.save(room);
            scoreService.updateScore(room.getRoomId());
            updatePlayers(room, null, PlayerStatus.AVAILABLE);
        }

        events.publishEvent(new GameChangedEvent(room.getRoomId(), gameMapper.toGameInfoResponse(game)));
    }

    private void updatePlayers(Room room, UUID roomId, PlayerStatus status) {
        playerRepository.updateRoom(room.getHostPlayerId(), roomId, status);
        playerRepository.updateRoom(room.getGuestPlayerId(), roomId, status);
    }
}