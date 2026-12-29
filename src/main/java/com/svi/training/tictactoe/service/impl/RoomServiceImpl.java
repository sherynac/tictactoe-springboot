package com.svi.training.tictactoe.service.impl;

import com.svi.training.tictactoe.dto.request.room.CreateRoomRequest;
import com.svi.training.tictactoe.dto.request.room.JoinRoomRequest;
import com.svi.training.tictactoe.dto.response.room.CreateRoomResponse;
import com.svi.training.tictactoe.dto.response.room.JoinRoomResponse;
import com.svi.training.tictactoe.service.RoomService;
import com.svi.training.tictactoe.entity.Room;
import com.svi.training.tictactoe.enums.ErrorMessages;
import com.svi.training.tictactoe.enums.PlayerSymbol;
import com.svi.training.tictactoe.exception.ResourceNotFoundException;
import com.svi.training.tictactoe.exception.RoomConflictException;
import com.svi.training.tictactoe.mapper.RoomMapper;
import com.svi.training.tictactoe.repository.PlayerRepository;
import com.svi.training.tictactoe.repository.RoomRepository;
import com.svi.training.tictactoe.util.RoomKeyGenerator;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RoomServiceImpl implements RoomService {
    private final RoomRepository roomRepository;
    private final PlayerRepository playerRepository;
    private final RoomMapper roomMapper;

    public RoomServiceImpl(RoomRepository roomRepository, PlayerRepository playerRepository, RoomMapper roomMapper) {
        this.roomRepository = roomRepository;
        this.playerRepository = playerRepository;
        this.roomMapper = roomMapper;
    }

    @Override
    public synchronized CreateRoomResponse createRoom(CreateRoomRequest request) {
        UUID hostPlayerId = request.getHostPlayerId();
        playerRepository.findById(hostPlayerId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.PLAYER_NOT_FOUND.getMessage()));

        if (roomRepository.findActiveByPlayerId(hostPlayerId).isPresent()) {
            throw new RoomConflictException(ErrorMessages.PLAYER_HAS_ACTIVE_ROOM.getMessage());
        }

        String roomKey;
        do {
            roomKey = RoomKeyGenerator.generate();
        } while (roomRepository.existsByRoomKey(roomKey));

        Room room = roomMapper.toEntity(hostPlayerId, roomKey);
        roomRepository.save(room);
        return roomMapper.toCreateRoomResponse(room, PlayerSymbol.X);
    }

    @Override
    public JoinRoomResponse joinRoom(JoinRoomRequest joinRoomRequest) {
        return null;
    }
}
