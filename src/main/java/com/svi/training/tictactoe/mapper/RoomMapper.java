package com.svi.training.tictactoe.mapper;

import com.svi.training.tictactoe.dto.response.game.GameInfoResponse;
import com.svi.training.tictactoe.dto.response.room.CreateRoomResponse;
import com.svi.training.tictactoe.dto.response.room.JoinRoomResponse;
import com.svi.training.tictactoe.dto.response.room.WatchRoomResponse;
import com.svi.training.tictactoe.entity.Game;
import com.svi.training.tictactoe.entity.Room;
import com.svi.training.tictactoe.enums.PlayerSymbol;
import com.svi.training.tictactoe.enums.RoomStatus;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class RoomMapper {

    public Room toEntity(UUID hostPlayerId, String roomKey) {
        Room room = new Room();
        room.setRoomId(UUID.randomUUID());
        room.setRoomKey(roomKey);
        room.setHostPlayerId(hostPlayerId);
        room.setRoomStatus(RoomStatus.WAITING);
        room.setCreatedAt(Instant.now());
        return room;
    }

    public CreateRoomResponse toCreateRoomResponse(Room room, PlayerSymbol hostSymbol) {
        return new CreateRoomResponse(
                room.getRoomId(), room.getRoomKey(), room.getHostPlayerId(), hostSymbol
        );
    }

    public JoinRoomResponse toJoinRoomResponse(Room room, GameInfoResponse game, PlayerSymbol playerSymbol) {
        return new JoinRoomResponse(room.getRoomId(), playerSymbol, game);
    }

    public WatchRoomResponse toWatchRoomResponse(Room room, GameInfoResponse game) {
        return new WatchRoomResponse(room.getRoomId(), game);
    }
}
