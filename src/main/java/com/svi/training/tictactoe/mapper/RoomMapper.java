package com.svi.training.tictactoe.mapper;

import com.svi.training.tictactoe.dto.response.room.CreateRoomResponse;
import com.svi.training.tictactoe.entity.Room;
import com.svi.training.tictactoe.enums.PlayerSymbol;
import com.svi.training.tictactoe.enums.RoomStatus;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class RoomMapper {

    public Room toEntity(UUID hostPlayerId, String roomKey) {
        Instant now = Instant.now();
        Room room = new Room();
        room.setRoomId(UUID.randomUUID());
        room.setRoomKey(roomKey);
        room.setHostPlayerId(hostPlayerId);
        room.setRoomStatus(RoomStatus.WAITING.name());
        room.setPlayerCount(1);
        room.setCreatedAt(now);
        room.setUpdatedAt(now);
        return room;
    }

    public CreateRoomResponse toCreateRoomResponse(Room room, PlayerSymbol hostSymbol) {
        return new CreateRoomResponse(
                room.getRoomId(), room.getRoomKey(), room.getHostPlayerId(), hostSymbol
        );
    }
}
