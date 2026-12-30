package com.svi.training.tictactoe;

import com.svi.training.tictactoe.config.RecordsConfig;
import com.svi.training.tictactoe.controller.GameController;
import com.svi.training.tictactoe.controller.RoomController;
import com.svi.training.tictactoe.service.impl.RecordRecoveryService;
import com.svi.training.tictactoe.dto.request.game.EndGameRequest;
import com.svi.training.tictactoe.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe.dto.request.room.CreateRoomRequest;
import com.svi.training.tictactoe.dto.request.room.JoinRoomRequest;
import com.svi.training.tictactoe.dto.request.room.RematchRequest;
import com.svi.training.tictactoe.dto.request.room.LeaveRoomRequest;
import com.svi.training.tictactoe.entity.Player;
import com.svi.training.tictactoe.entity.Room;
import com.svi.training.tictactoe.enums.GameStatus;
import com.svi.training.tictactoe.enums.PlayerSymbol;
import com.svi.training.tictactoe.enums.PlayerStatus;
import com.svi.training.tictactoe.event.GameChangedEvent;
import com.svi.training.tictactoe.event.GameMoveRejectedEvent;
import com.svi.training.tictactoe.exception.GameConflictException;
import com.svi.training.tictactoe.event.RoomGameStartedEvent;
import com.svi.training.tictactoe.enums.RoomStatus;
import com.svi.training.tictactoe.exception.GlobalExceptionHandler;
import com.svi.training.tictactoe.exception.InvalidMoveException;
import com.svi.training.tictactoe.exception.RoomConflictException;
import com.svi.training.tictactoe.mapper.GameMapper;
import com.svi.training.tictactoe.mapper.MoveMapper;
import com.svi.training.tictactoe.mapper.RoomMapper;
import com.svi.training.tictactoe.repository.impl.GameRepositoryImpl;
import com.svi.training.tictactoe.repository.impl.RoomRepositoryImpl;
import com.svi.training.tictactoe.repository.impl.PlayerRepositoryImpl;
import com.svi.training.tictactoe.service.impl.GameServiceImpl;
import com.svi.training.tictactoe.service.impl.RoomServiceImpl;
import com.svi.training.tictactoe.service.impl.ScoreServiceImpl;
import com.svi.training.tictactoe.service.impl.HistoryServiceImpl;
import com.svi.training.tictactoe.exception.InvalidPaginationException;
import com.svi.training.tictactoe.service.LifecycleLock;
import com.svi.training.tictactoe.service.RoomGameCoordinator;
import com.svi.training.tictactoe.service.impl.RoomGameCoordinatorImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.file.Path;
import java.nio.file.Files;
import java.time.Instant;
import java.util.ArrayList;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GameEndApiTests {
    @TempDir(factory = WorkspaceTempDirFactory.class) Path directory;
    private UUID host;
    private UUID guest;
    private UUID gameId;
    private UUID roomId;
    private RecordsConfig config;
    private GameServiceImpl service;
    private RoomGameCoordinator coordinator;
    private LifecycleLock lock;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        config = new RecordsConfig();
        config.setGames(directory.resolve("games").toString());
        config.setRooms(directory.resolve("rooms").toString());
        config.setPlayers(directory.resolve("players").toString());
        host = UUID.randomUUID();
        guest = UUID.randomUUID();
        savePlayer(host, "Isaw Master");
        savePlayer(guest, "Quick Quick");
        service = newService();
        Room room = new Room();
        roomId = UUID.randomUUID();
        room.setRoomId(roomId);
        room.setRoomKey("TEST123");
        room.setHostPlayerId(host);
        room.setGuestPlayerId(guest);
        room.setCreatedAt(Instant.now());
        room.setRoomStatus(RoomStatus.IN_GAME);
        gameId = service.startGame(roomId, host, guest).getGameId();
        room.addGameId(gameId);
        new RoomRepositoryImpl(config).save(room);
        lock = new LifecycleLock();
        var rooms = new RoomRepositoryImpl(config);
        coordinator = new RoomGameCoordinatorImpl(rooms, service, new GameMapper(), event -> {}, lock);
        var roomService = new RoomServiceImpl(rooms, new PlayerRepositoryImpl(config), new RoomMapper(),
                service, new GameMapper(), coordinator, lock, event -> {});
        mvc = MockMvcBuilders.standaloneSetup(new GameController(coordinator),
                        new RoomController(roomService, new ScoreServiceImpl(rooms, service, lock), coordinator))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    private GameServiceImpl newService() {
        return new GameServiceImpl(new GameRepositoryImpl(config), new PlayerRepositoryImpl(config),
                new MoveMapper(), event -> {});
    }

    private void savePlayer(UUID id, String name) {
        Player player = new Player();
        player.setPlayerId(id);
        player.setPlayerName(name);
        player.setPlayerStatus(PlayerStatus.AVAILABLE);
        new PlayerRepositoryImpl(config).save(player);
    }

    @Test
    void namesAreIncludedInJoinWatchAndGameEvents() {
        UUID newHost = UUID.randomUUID();
        UUID newGuest = UUID.randomUUID();
        savePlayer(newHost, "Alice");
        savePlayer(newGuest, "Bob");
        var events = new ArrayList<Object>();
        var rooms = new RoomRepositoryImpl(config);
        var players = new PlayerRepositoryImpl(config);
        var games = new GameServiceImpl(new GameRepositoryImpl(config), players, new MoveMapper(), events::add);
        var lock = new LifecycleLock();
        var lifecycle = new RoomGameCoordinatorImpl(rooms, games, new GameMapper(), events::add, lock);
        var roomService = new RoomServiceImpl(rooms, players, new RoomMapper(), games, new GameMapper(), lifecycle, lock, events::add);
        var request = new CreateRoomRequest(newHost);
        var room = roomService.createRoom(request);
        var joined = roomService.joinRoom(room.roomKey(), new JoinRoomRequest(newGuest)).game();
        assertEquals("Alice", joined.hostPlayerName());
        assertEquals("Bob", joined.guestPlayerName());
        assertEquals(joined, roomService.watchRoom(room.roomKey()).game());
        var started = events.stream().filter(RoomGameStartedEvent.class::isInstance)
                .map(RoomGameStartedEvent.class::cast).findFirst().orElseThrow();
        assertEquals(joined, started.game());
        lifecycle.saveMove(joined.gameId(), new SaveMoveRequest(newHost, PlayerSymbol.X, 0));
        var changed = (GameChangedEvent) events.getLast();
        assertEquals("Alice", changed.game().hostPlayerName());
        assertEquals("Bob", changed.game().guestPlayerName());
    }

    @Test
    void rematchRequiresBothPlayersAndScoresForfeit() {
        coordinator.endGame(gameId, new EndGameRequest(host));
        var scores = new ScoreServiceImpl(new RoomRepositoryImpl(config), service, new LifecycleLock());
        assertEquals(1, scores.getScore(roomId).guestWins());
        var first = new RematchRequest(gameId, host);
        assertFalse(coordinator.rematch(roomId, first).started());
        assertFalse(coordinator.rematch(roomId, first).started());
        var second = new RematchRequest(gameId, guest);
        var started = coordinator.rematch(roomId, second);
        assertTrue(started.started());
        assertNotEquals(gameId, started.game().gameId());
        assertThrows(RoomConflictException.class, () -> coordinator.rematch(roomId, second));
        assertEquals(1, scores.getScore(roomId).guestWins());
        assertEquals(GameStatus.ABANDONED, service.getGame(gameId).getGameStatus());
    }

    @Test
    void rematchCannotEndAnActiveGame() {
        var request = new RematchRequest(gameId, host);
        assertThrows(RoomConflictException.class, () -> coordinator.rematch(roomId, request));
        assertEquals(GameStatus.IN_PROGRESS, service.getGame(gameId).getGameStatus());
    }

    @Test
    void scoreAndRematchHttpContract() throws Exception {
        coordinator.endGame(gameId, new EndGameRequest(guest));
        mvc.perform(get("/api/v1/rooms/{id}/score", roomId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.hostWins").value(1));
        mvc.perform(post("/api/v1/rooms/{id}/rematch", roomId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"gameId\":\"" + gameId + "\",\"playerId\":\"" + host + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.started").value(false));
        mvc.perform(post("/api/v1/rooms/{id}/rematch", roomId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"gameId\":\"" + gameId + "\",\"playerId\":\"" + guest + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.started").value(true))
                .andExpect(jsonPath("$.data.game.hostPlayerName").value("Isaw Master"));
    }

    @Test
    void drawsCountAndBusyPlayersCannotRematch() {
        int[] cells = {0, 1, 2, 4, 3, 5, 7, 6, 8};
        for (int i = 0; i < cells.length; i++) {
            coordinator.saveMove(gameId, new SaveMoveRequest(i % 2 == 0 ? host : guest,
                    i % 2 == 0 ? PlayerSymbol.X : PlayerSymbol.O, cells[i]));
        }
        var scores = new ScoreServiceImpl(new RoomRepositoryImpl(config), service, lock);
        assertEquals(1, scores.getScore(roomId).draws());
        var rooms = new RoomServiceImpl(new RoomRepositoryImpl(config), new PlayerRepositoryImpl(config),
                new RoomMapper(), service, new GameMapper(), coordinator, lock, event -> {});
        var create = new CreateRoomRequest(host);
        rooms.createRoom(create);
        var request = new RematchRequest(gameId, guest);
        assertThrows(RoomConflictException.class, () -> coordinator.rematch(roomId, request));
    }

    @Test
    void migratesExistingGameMetadataWithoutOverwritingMoves() throws Exception {
        coordinator.saveMove(gameId, new SaveMoveRequest(host, PlayerSymbol.X, 0));
        Files.delete(directory.resolve("games").resolve(gameId + ".meta"));
        new RecordRecoveryService(new RoomRepositoryImpl(config), new GameRepositoryImpl(config), service).initialize();
        assertEquals('X', service.getGame(gameId).getBoard().charAt(0));
        assertEquals(guest, service.getGame(gameId).getGuestPlayerId());
    }

    @Test
    void skipsMalformedRoomsAndRepairsFinishedRoomAfterRestart() throws Exception {
        coordinator.endGame(gameId, new EndGameRequest(host));
        var rooms = new RoomRepositoryImpl(config);
        var room = rooms.findById(roomId).orElseThrow();
        room.setRoomStatus(RoomStatus.IN_GAME);
        rooms.save(room);
        Files.writeString(directory.resolve("rooms").resolve("broken.txt"), "");
        assertEquals(1, rooms.findAll().size());
        new RecordRecoveryService(rooms, new GameRepositoryImpl(config), service).initialize();
        assertEquals(RoomStatus.FINISHED, rooms.findById(roomId).orElseThrow().getRoomStatus());
    }

    @Test
    void endedGamePublishesMoveRejection() {
        coordinator.endGame(gameId, new EndGameRequest(host));
        var events = new ArrayList<Object>();
        var lifecycle = new RoomGameCoordinatorImpl(new RoomRepositoryImpl(config), service,
                new GameMapper(), events::add, lock);
        assertThrows(GameConflictException.class,
                () -> lifecycle.saveMove(gameId, new SaveMoveRequest(guest, PlayerSymbol.O, 0)));
        assertInstanceOf(GameMoveRejectedEvent.class, events.getFirst());
    }

    @Test
    void historyPagesAndReplayUseSavedGames() {
        coordinator.saveMove(gameId, new SaveMoveRequest(host, PlayerSymbol.X, 0));
        var history = new HistoryServiceImpl(new RoomRepositoryImpl(config), new GameRepositoryImpl(config),
                new PlayerRepositoryImpl(config), service, new GameMapper(), lock);
        var page = history.getPlayerGamesPage(host, 1, 10);
        assertEquals(1, page.total());
        assertEquals(gameId, page.games().getFirst().gameId());
        assertTrue(history.getPlayerGamesPage(host, 2, 10).games().isEmpty());
        assertThrows(InvalidPaginationException.class, () -> history.getPlayerGamesPage(host, 0, 10));
        assertThrows(InvalidPaginationException.class, () -> history.getPlayerGamesPage(host, 1, 101));
        assertEquals(0, history.getReplay(gameId).moves().getFirst().location());
    }

    @Test
    void unreadableFilesDoNotBreakPlayerOrGameLists() throws Exception {
        Files.writeString(directory.resolve("players").resolve(UUID.randomUUID() + "_info.txt"), "");
        var players = new PlayerRepositoryImpl(config);
        assertEquals(2, players.findAll().size());
        assertTrue(players.existsByName("Isaw Master"));
        Files.writeString(directory.resolve("games").resolve(gameId + ".txt"), "invalid move");
        var history = new HistoryServiceImpl(new RoomRepositoryImpl(config), new GameRepositoryImpl(config),
                players, service, new GameMapper(), lock);
        assertTrue(history.getGames(null).isEmpty());
        assertThrows(RuntimeException.class, () -> history.getGame(gameId));
    }

    @Test
    void historyOrdersGamesByCreationTime() {
        var gameRepository = new GameRepositoryImpl(config);
        var roomRepository = new RoomRepositoryImpl(config);
        UUID newerId = service.startGame(roomId, host, guest).getGameId();
        var room = roomRepository.findById(roomId).orElseThrow();
        room.addGameId(newerId);
        roomRepository.save(room);
        var older = gameRepository.findParticipants(gameId).orElseThrow();
        var newer = gameRepository.findParticipants(newerId).orElseThrow();
        gameRepository.saveParticipants(new com.svi.training.tictactoe.entity.GameParticipants(
                older.gameId(), older.roomId(), host, guest, Instant.parse("2025-01-01T00:00:00Z")));
        gameRepository.saveParticipants(new com.svi.training.tictactoe.entity.GameParticipants(
                newer.gameId(), newer.roomId(), host, guest, Instant.parse("2025-02-01T00:00:00Z")));
        var history = new HistoryServiceImpl(roomRepository, gameRepository, new PlayerRepositoryImpl(config),
                service, new GameMapper(), lock);
        assertEquals(newerId, history.getPlayerGamesPage(host, 1, 1).games().getFirst().gameId());
        assertEquals(gameId, history.getPlayerGamesPage(host, 2, 1).games().getFirst().gameId());
    }

    @Test
    void waitingHostCanLeaveAndCreateAnotherRoom() throws Exception {
        UUID other = UUID.randomUUID();
        savePlayer(other, "Lobby Host");
        var request = new CreateRoomRequest(other);
        var rooms = new RoomRepositoryImpl(config);
        var roomService = new RoomServiceImpl(rooms, new PlayerRepositoryImpl(config), new RoomMapper(),
                service, new GameMapper(), coordinator, lock, event -> {});
        var waiting = roomService.createRoom(request);
        assertEquals(1, roomService.getLobbyRooms().rooms().size());
        var leave = new LeaveRoomRequest(other);
        assertEquals(RoomStatus.CLOSED, roomService.leaveRoom(waiting.roomId(), leave).status());
        assertTrue(roomService.getLobbyRooms().rooms().isEmpty());
        assertNotNull(roomService.createRoom(request));
        mvc.perform(post("/api/v1/rooms/{id}/leave", roomId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerId\":\"" + host + "\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void hostForfeitsAndOutcomeSurvivesRestart() throws Exception {
        mvc.perform(post("/api/v1/games/{id}/end", gameId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerId\":\"" + host + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.gameId").value(gameId.toString()))
                .andExpect(jsonPath("$.data.status").value("ABANDONED"))
                .andExpect(jsonPath("$.data.result").value("ABANDONED"))
                .andExpect(jsonPath("$.data.winnerId").value(guest.toString()))
                .andExpect(jsonPath("$.data.endedAt").isNotEmpty());
        var restored = newService().getGame(gameId);
        assertEquals(GameStatus.ABANDONED, restored.getGameStatus());
        assertEquals(guest, restored.getWinnerId());
        assertNull(restored.getNextSymbol());
        assertEquals(RoomStatus.FINISHED, new RoomRepositoryImpl(config).findById(roomId).orElseThrow().getRoomStatus());
        assertTrue(new RoomRepositoryImpl(config).findActiveByPlayerId(host).isEmpty());
        assertThrows(InvalidMoveException.class, () -> service.saveMove(gameId, new SaveMoveRequest(host, PlayerSymbol.X, 0)));
        mvc.perform(post("/api/v1/games/{id}/end", gameId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerId\":\"" + guest + "\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void guestForfeitsToHost() {
        assertEquals(host, service.endGame(gameId, new EndGameRequest(guest)).getWinnerId());
    }

    @Test
    void rejectsInvalidRequestsWithoutEndingGame() throws Exception {
        mvc.perform(post("/api/v1/games/{id}/end", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerId\":\"" + host + "\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/games/{id}/end", "invalid").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerId\":\"" + host + "\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/games/{id}/end", gameId).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/games/{id}/end", gameId).contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/games/{id}/end", gameId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerId\":\"" + UUID.randomUUID() + "\"}"))
                .andExpect(status().isUnprocessableContent());
        assertEquals(GameStatus.IN_PROGRESS, service.getGame(gameId).getGameStatus());
    }

    @Test
    void cannotForfeitAfterWinningMove() throws Exception {
        int[] locations = {0, 3, 1, 4, 2};
        for (int i = 0; i < locations.length; i++) {
            boolean hostTurn = i % 2 == 0;
            service.saveMove(gameId, new SaveMoveRequest(hostTurn ? host : guest,
                    hostTurn ? PlayerSymbol.X : PlayerSymbol.O, locations[i]));
        }
        assertEquals(GameStatus.COMPLETED, service.getGame(gameId).getGameStatus());
        mvc.perform(post("/api/v1/games/{id}/end", gameId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerId\":\"" + host + "\"}"))
                .andExpect(status().isConflict());
    }
}
