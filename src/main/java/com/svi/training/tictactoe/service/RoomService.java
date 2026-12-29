package com.svi.training.tictactoe.service;

import com.svi.training.tictactoe.dto.request.room.CreateRoomRequest;
import com.svi.training.tictactoe.dto.request.room.JoinRoomRequest;
import com.svi.training.tictactoe.dto.response.room.CreateRoomResponse;
import com.svi.training.tictactoe.dto.response.room.JoinRoomResponse;

public interface RoomService {
    CreateRoomResponse createRoom(CreateRoomRequest createRoomRequest);
    JoinRoomResponse joinRoom(JoinRoomRequest joinRoomRequest);
}
