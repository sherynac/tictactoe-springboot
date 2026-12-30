package com.svi.training.tictactoe.controller;

import com.svi.training.tictactoe.dto.request.room.CreateRoomRequest;
import com.svi.training.tictactoe.dto.request.room.JoinRoomRequest;
import com.svi.training.tictactoe.dto.request.room.RematchRequest;
import com.svi.training.tictactoe.dto.request.room.LeaveRoomRequest;
import com.svi.training.tictactoe.dto.response.room.LeaveRoomResponse;
import com.svi.training.tictactoe.dto.response.room.LobbyRoomsResponse;
import com.svi.training.tictactoe.dto.response.room.CreateRoomResponse;
import com.svi.training.tictactoe.dto.response.room.GetScoreResponse;
import com.svi.training.tictactoe.dto.response.room.JoinRoomResponse;
import com.svi.training.tictactoe.dto.response.room.RematchResponse;
import com.svi.training.tictactoe.dto.response.room.WatchRoomResponse;
import com.svi.training.tictactoe.service.RoomService;
import com.svi.training.tictactoe.service.RoomGameCoordinator;
import com.svi.training.tictactoe.service.ScoreService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rooms")
public class RoomController {
    private final RoomService roomService;
    private final ScoreService scoreService;
    private final RoomGameCoordinator coordinator;

    public RoomController(RoomService roomService, ScoreService scoreService, RoomGameCoordinator coordinator) {
        this.roomService = roomService;
        this.scoreService = scoreService;
        this.coordinator = coordinator;
    }

    @PostMapping
    public ResponseEntity<CreateRoomResponse> createRoom(@Valid @RequestBody CreateRoomRequest request) {
        CreateRoomResponse response = roomService.createRoom(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<LobbyRoomsResponse> getLobbyRooms() {
        return ResponseEntity.ok(roomService.getLobbyRooms());
    }

    @PostMapping("/{roomId}/leave")
    public ResponseEntity<LeaveRoomResponse> leaveRoom(
            @PathVariable UUID roomId, @Valid @RequestBody LeaveRoomRequest request) {
        return ResponseEntity.ok(roomService.leaveRoom(roomId, request));
    }

    @PostMapping("/{roomKey}/join")
    public ResponseEntity<JoinRoomResponse> joinRoom(@PathVariable String roomKey,
                                                                  @Valid @RequestBody JoinRoomRequest request) {
        JoinRoomResponse response = roomService.joinRoom(roomKey, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{roomKey}")
    public ResponseEntity<WatchRoomResponse> watchRoom(@PathVariable String roomKey) {
        return ResponseEntity.ok(roomService.watchRoom(roomKey));
    }

    @PostMapping("/{roomId}/rematch")
    public ResponseEntity<RematchResponse> rematch(
            @PathVariable UUID roomId, @Valid @RequestBody RematchRequest request) {
        RematchResponse response = coordinator.rematch(roomId, request);
        return ResponseEntity.status(response.started() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(response);
    }

    @GetMapping("/{roomId}/score")
    public ResponseEntity<GetScoreResponse> getScore(@PathVariable UUID roomId) {
        return ResponseEntity.ok(scoreService.getScore(roomId));
    }
}
