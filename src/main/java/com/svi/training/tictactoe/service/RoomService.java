package com.svi.training.tictactoe.service;

import com.svi.training.tictactoe.dto.request.room.CreateRoomRequest;
import com.svi.training.tictactoe.dto.request.room.JoinRoomRequest;
import com.svi.training.tictactoe.dto.response.room.CreateRoomResponse;
import com.svi.training.tictactoe.dto.response.room.JoinRoomResponse;
import com.svi.training.tictactoe.dto.response.room.WatchRoomResponse;
import com.svi.training.tictactoe.dto.request.room.LeaveRoomRequest;
import com.svi.training.tictactoe.dto.response.room.LeaveRoomResponse;
import com.svi.training.tictactoe.dto.response.room.LobbyRoomsResponse;
import java.util.UUID;


public interface RoomService {
    CreateRoomResponse createRoom(CreateRoomRequest createRoomRequest);
    JoinRoomResponse joinRoom(String roomKey, JoinRoomRequest joinRoomRequest);
    WatchRoomResponse watchRoom(String roomKey);
    LobbyRoomsResponse getLobbyRooms();
    LeaveRoomResponse leaveRoom(UUID roomId, LeaveRoomRequest request);
}
