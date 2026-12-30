# Tic Tac Toe Spring Boot

Java 25 and Spring Boot 4 backend for the Tic Tac Toe application. Players create rooms, join games, submit moves, forfeit, request rematches and view scores and history. Records are stored as comma-separated text under `records/`.

## Run

Install JDK 25. From the repository root, run

```powershell
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

On macOS or Linux, use `./mvnw` in place of `.\mvnw.cmd`. The default port is 8081. Check `GET /actuator/health`.

Settings are in `src/main/resources/application.properties`. The record paths are relative to the working directory. Local records are ignored by Git.

## API

Responses use the `data` and `msg` envelope. Errors include a status, message and optional field errors.

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/v1/players` | Create a player with `{"playerName":"Alice"}` |
| GET | `/api/v1/players` | List players |
| GET | `/api/v1/players/{playerId}` | Retrieve a player |
| GET | `/api/v1/players/{playerId}/games` | List a player's games |
| POST | `/api/v1/rooms` | Create a room with `{"hostPlayerId":"<uuid>"}` |
| GET | `/api/v1/rooms` | List waiting rooms in the lobby |
| GET | `/api/v1/rooms/{roomKey}` | Watch an active or finished room |
| POST | `/api/v1/rooms/{roomKey}/join` | Join with `{"playerId":"<uuid>"}` |
| POST | `/api/v1/rooms/{roomId}/leave` | Close a waiting or finished room with `{"playerId":"<uuid>"}` |
| GET | `/api/v1/rooms/{roomId}/score` | Get host wins, guest wins and draws |
| POST | `/api/v1/rooms/{roomId}/rematch` | Request or accept with `{"gameId":"<uuid>","playerId":"<uuid>"}` |
| GET | `/api/v1/games` | List games |
| GET | `/api/v1/games/{gameId}` | Get a game |
| GET | `/api/v1/games/{gameId}/replay` | Get moves in order |
| POST | `/api/v1/games/{gameId}/moves` | Submit `{"playerId":"<uuid>","symbol":"X","location":0}` |
| POST | `/api/v1/games/{gameId}/end` | Forfeit with `{"playerId":"<uuid>"}` |

Player game history always returns `games`, `page`, `size` and `total` inside `data`.
The defaults are page 1 and size 10. Page must be positive and size must be between 1 and 100.
Games are ordered by creation time, newest first. Older records without a creation time use the first move time when available.

Joining starts the game. X moves first. Locations run from 0 to 8 in row-major order. Both players must request the same finished game to start a rematch. Forfeits count as wins for the opponent.

## Live updates

Connect a STOMP client to `/ws` and subscribe to

- `/topic/lobby` for the current waiting-room list after lobby changes
- `/topic/rooms/{roomId}` for game updates
- `/topic/rooms/{roomId}/rematch` for rematch requests
- `/topic/rooms/{roomId}/errors` for rejected moves

Submit moves through the REST endpoint. The game response includes host and guest IDs and names.

## Demo and tests

Import `postman/TicTacToe.postman_collection.json`. Run Health, Players, Rooms and Join and Watch in order. REST Moves creates separate games for a win and a draw. End Game and Score and Rematch use the game from Join and Watch.

Run `./mvnw test` or `.\mvnw.cmd test` for automated tests. The optional `postman/test-save-moves.mjs` script plays a winning sequence on a fresh game with Node.js 18 or newer

```text
node postman/test-save-moves.mjs <gameId> <hostId> <guestId>
```

## Persistence

Room, player and game files are written using a temporary file and replacement. Unreadable room files are logged and skipped. On startup, the application fills missing game metadata from room records and repairs rooms whose current game has already ended. Metadata migration assumes a room kept the same participants across its games.

Lifecycle writes are coordinated within one application instance. Multiple instances require shared transactional storage or locking.


## Java 8 migration notes

The old service accepted arbitrary game IDs at `POST /api/v1/games/save`. The current API creates games through room joins and saves moves at `POST /api/v1/games/{gameId}/moves`. Update callers to use the returned game ID and player ID. The old move-list endpoint maps to `GET /api/v1/games/{gameId}/replay`. Player history remains available at `GET /api/v1/players/{playerId}/games`. Health checks use Actuator. Existing Java 8 record files require a separate data conversion.
