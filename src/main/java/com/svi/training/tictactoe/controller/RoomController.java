package com.svi.training.tictactoe.controller;

import com.svi.training.tictactoe.dto.request.room.CreateRoomRequest;
import com.svi.training.tictactoe.dto.request.room.JoinRoomRequest;
import com.svi.training.tictactoe.dto.request.room.RematchRequest;
import com.svi.training.tictactoe.dto.request.room.LeaveRoomRequest;
import com.svi.training.tictactoe.dto.response.room.CreateRoomResponse;
import com.svi.training.tictactoe.dto.response.room.GetScoreResponse;
import com.svi.training.tictactoe.dto.response.room.JoinRoomResponse;
import com.svi.training.tictactoe.dto.response.room.RematchResponse;
import com.svi.training.tictactoe.dto.response.room.WatchRoomResponse;
import com.svi.training.tictactoe.service.RoomService;
import com.svi.training.tictactoe.service.RoomGameCoordinator;
import com.svi.training.tictactoe.service.ScoreService;
import com.svi.training.tictactoe.dto.response.room.RoomLookupResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

    @GetMapping(params = "roomKey")
    public ResponseEntity<RoomLookupResponse> findRoom(@RequestParam String roomKey) {
        RoomLookupResponse response = roomService.findRoom(roomKey);
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @PostMapping("/{roomId}/leave")
    public ResponseEntity<Void> leaveRoom(@PathVariable UUID roomId,
                                          @Valid @RequestBody LeaveRoomRequest request) {
        roomService.leaveRoom(roomId, request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .build();
    }

    @PostMapping("/{roomId}/join")
    public ResponseEntity<JoinRoomResponse> joinRoom(@PathVariable UUID roomId,
                                                     @Valid @RequestBody JoinRoomRequest request) {
        JoinRoomResponse response = roomService.joinRoom(roomId, request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @GetMapping("/{roomId}/watch")
    public ResponseEntity<WatchRoomResponse> watchRoom(@PathVariable UUID roomId) {
        WatchRoomResponse response = roomService.watchRoom(roomId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @PostMapping("/{roomId}/rematch")
    public ResponseEntity<RematchResponse> rematch(@PathVariable UUID roomId,
                                                   @Valid @RequestBody RematchRequest request) {
        RematchResponse response = coordinator.rematch(roomId, request);
        return ResponseEntity.status(response.started() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(response);
    }

    @GetMapping("/{roomId}/score")
    public ResponseEntity<GetScoreResponse> getScore(@PathVariable UUID roomId) {
        GetScoreResponse response = scoreService.getScore(roomId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
}