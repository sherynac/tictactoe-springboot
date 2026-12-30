package com.svi.training.tictactoe.service;

import com.svi.training.tictactoe.dto.request.room.CreateRoomRequest;
import com.svi.training.tictactoe.dto.request.room.JoinRoomRequest;
import com.svi.training.tictactoe.dto.response.room.CreateRoomResponse;
import com.svi.training.tictactoe.dto.response.room.JoinRoomResponse;
import com.svi.training.tictactoe.dto.response.room.WatchRoomResponse;
import com.svi.training.tictactoe.dto.request.room.LeaveRoomRequest;

import java.util.UUID;


public interface RoomService {
    CreateRoomResponse createRoom(CreateRoomRequest createRoomRequest);
    JoinRoomResponse joinRoom(String roomKey, JoinRoomRequest joinRoomRequest);
    WatchRoomResponse watchRoom(String roomKey);
    void leaveRoom(UUID roomId, LeaveRoomRequest request);
}
