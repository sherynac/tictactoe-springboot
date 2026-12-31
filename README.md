# Tic-Tac-Toe Backend

A REST API and WebSocket backend for a multiplayer Tic-Tac-Toe application. It manages players, rooms, games, moves, scores, rematches, and spectator access.

## Tech Stack

- Java 25
- Spring Boot 4.2.1
- Spring MVC
- Jakarta Bean Validation
- Spring WebSocket with STOMP
- Maven
- File-based persistence under `records/`

## Getting Started

### Requirements

- JDK 25
- Maven (or use the included Maven Wrapper)

### Run the application

Windows:

```bash
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
./mvnw spring-boot:run
```

The server runs at `http://localhost:8081`.

Build the application on Windows with:

```bash
.\mvnw.cmd clean package
```

On macOS/Linux, use `./mvnw clean package`.

## Configuration and Data Storage

Application settings are in `src/main/resources/application.properties`:

```properties
server.port=8081
game.history.paths.games=./records/games
game.history.paths.players=./records/players
game.history.paths.rooms=./records/rooms
game.history.paths.moves=./records/moves
game.history.paths.scores=./records/scores
```

The backend stores game, player, room, move, and score records in separate configured directories. These paths are relative to the application's working directory.

## REST API

Base URL: `http://localhost:8081/api/v1`

All request bodies use JSON. Include `Content-Type: application/json` when sending a body.

### Players

| Method | Endpoint | Description | Success |
|---|---|---|---|
| `POST` | `/players` | Create a player | `201 Created` |
| `GET` | `/players` | Get player statistics | `200 OK` |
| `GET` | `/players/{playerId}/games?page=1` | Get a player's paginated game history | `200 OK` |

Create player body:

```json
{
  "playerName": "Player One"
}
```

Player names are trimmed, required, limited to 15 characters, and may contain only letters, numbers, and spaces. Duplicate names are rejected.

### Rooms

| Method | Endpoint | Description | Success |
|---|---|---|---|
| `POST` | `/rooms` | Create a room for a host player | `201 Created` |
| `GET` | `/rooms?roomKey={roomKey}` | Look up a room using its room key | `200 OK` |
| `POST` | `/rooms/{roomId}/join` | Join a waiting room as the second player | `200 OK` |
| `GET` | `/rooms/{roomId}/watch` | Retrieve room/game state for a spectator | `200 OK` |
| `POST` | `/rooms/{roomId}/leave` | Leave and close an eligible room | `204 No Content` |
| `GET` | `/rooms/{roomId}/score` | Get the room's accumulated score | `200 OK` |
| `POST` | `/rooms/{roomId}/rematch` | Request a rematch; the second request starts it | `200 OK` or `201 Created` |

Create room body:

```json
{
  "hostPlayerId": "PLAYER_UUID"
}
```

Join and leave body:

```json
{
  "playerId": "PLAYER_UUID"
}
```

Rematch body:

```json
{
  "gameId": "GAME_UUID",
  "playerId": "PLAYER_UUID"
}
```

The host is assigned `X`; the guest is assigned `O`. A room begins in `WAITING`. When the guest joins, the backend starts the game and the room moves to `IN_GAME`. When a game ends, the room moves to `FINISHED`. An eligible leave request closes the room.

### Games

| Method | Endpoint | Description | Success |
|---|---|---|---|
| `POST` | `/games/save` | Save a move (gameId is supplied in the request body) | `200 OK` |
| `POST` | `/games/end` | End/forfeit the game (gameId is supplied in the request body) | `200 OK` |
| `GET` | `/games/{gameId}` | Retrieve the move replay | `200 OK` |

Save move body:

```json
{
  "gameId": "GAME_UUID",
  "playerId": "PLAYER_UUID",
  "symbol": "X",
  "location": 4
}
```

`symbol` must be `X` or `O`. `location` is a zero-based board index from `0` to `8`:

```text
0 | 1 | 2
---------
3 | 4 | 5
---------
6 | 7 | 8
```

The backend validates the game state, player/symbol association, turn order, and whether the selected cell is available.

End game body:

```json
{
  "playerId": "PLAYER_UUID"
}
```

The replay response contains the game ID and an ordered list of moves. Each move includes its move number, player ID, symbol, board location, and save timestamp.

## WebSocket

The backend exposes a STOMP WebSocket endpoint:

```text
ws://localhost:8081/ws
```

Clients subscribe to these destinations:

| Destination | Purpose |
|---|---|
| `/topic/rooms/{roomId}` | Game started and game state changed events |
| `/topic/rooms/{roomId}/rematch` | Rematch request notifications |
| `/topic/rooms/{roomId}/errors` | Move rejection notifications |

The WebSocket broadcasts server-side events to subscribed clients. REST endpoints remain responsible for commands such as saving a move, ending a game, joining a room, and requesting a rematch.

## Game and Room States

### Room status

- `WAITING` — waiting for the second player.
- `IN_GAME` — a game is currently active.
- `FINISHED` — the current game has ended.
- `CLOSED` — the room has been closed.

### Game status

- `IN_PROGRESS` — moves can be made.
- `COMPLETED` — the game ended normally.
- `ABANDONED` — the game ended by forfeit/abandonment.

### Player status

- `AVAILABLE`
- `IN_ROOM`
- `IN_GAME`

## Error Responses

Errors use a consistent JSON structure:

```json
{
  "timestamp": "2026-01-01T00:00:00Z",
  "status": 422,
  "error": "Unprocessable Content",
  "message": "Description of the error",
  "path": "/api/v1/games/save",
  "fieldErrors": null
}
```

Validation failures include `fieldErrors`, containing the invalid field and its validation message.

| Status | Meaning |
|---|---|
| `400 Bad Request` | Invalid request body, invalid parameter, or validation failure |
| `404 Not Found` | Requested player, room, game, or endpoint was not found |
| `409 Conflict` | Duplicate player name or conflicting room/game state |
| `422 Unprocessable Content` | Invalid move or room membership/business-rule violation |
| `415 Unsupported Media Type` | Unsupported request content type |
| `500 Internal Server Error` | Unexpected server error |

## Postman

Import `TicTacToe.postman_collection.final.json` into Postman.

Set the collection variable `baseUrl` to:

```text
http://localhost:8081
```

Run dependent requests in folder order. The collection creates test players and rooms, then uses generated IDs in subsequent requests. The Game folder includes a complete game sequence and replay checks.

## Project Structure

```text
src/main/java/com/svi/training/tictactoe/
├── config/          # WebSocket and records configuration/initialization
├── controller/      # REST controllers
├── dto/             # Request and response records
├── entity/          # Player, Room, Game, Move, and score models
├── enums/           # Statuses, symbols, and messages
├── event/           # Application events
├── exception/       # Domain exceptions and global exception handling
├── mapper/          # Entity/DTO mapping
├── realtime/        # Application event listeners and WebSocket broadcasts
├── repository/      # Persistence interfaces and file-backed implementations
├── service/         # Service contracts and lifecycle coordination
└── util/            # Board, file, entity, and room-key utilities
```

### Main responsibilities

- `PlayerController` and `PlayerService` handle player creation, statistics, and game history.
- `RoomController` and `RoomService` handle room creation, lookup, joining, watching, leaving, and room lifecycle.
- `GameController` exposes game move, end-game, and replay endpoints.
- `RoomGameCoordinator` coordinates operations that affect both a room and its active game, including starting games, processing moves, ending games, and rematches.
- `GameService` handles game state, move, and replay operations.
- `ScoreService` handles room score operations.
- `RoomGameEventListener` broadcasts application events through WebSocket destinations.
- Repository implementations persist records to the configured files.


### Game request bodies

The save and end operations now receive `gameId` in the JSON request body, not in the URL.

**Save a move — `POST /api/v1/games/save`**

```json
{
  "gameId": "GAME_UUID",
  "playerId": "PLAYER_UUID",
  "symbol": "X",
  "location": 4
}
```

**End a game — `POST /api/v1/games/end`**

```json
{
  "gameId": "GAME_UUID",
  "playerId": "PLAYER_UUID"
}
```

**Get a replay — `GET /api/v1/games/{gameId}`**

The game ID remains a path variable for replay retrieval.
