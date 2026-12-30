# Tic Tac Toe Spring Boot

Java 25 and Spring Boot 4 backend for the Tic Tac Toe application. Players can create rooms, join games, submit moves, forfeit games, request rematches, view room scores, and retrieve player game history and game replays.

Game, player, room, move, and score records are stored in separate comma-separated text files under `records/`.

## Requirements

- JDK 25
- Maven Wrapper (included in the repository)

## Run

From the repository root:

**Windows (PowerShell):**

```powershell
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

The application runs on port `8081` by default.

Check the application health:

```http
GET http://localhost:8081/actuator/health
```

Application settings are in `src/main/resources/application.properties`. Record paths are relative to the process working directory.

## REST API

Base URL:

```text
http://localhost:8081/api/v1
```

Successful responses return their response DTO directly. Endpoints that accept request bodies use JSON. UUID path and body values must be valid UUIDs.

### Players

| Method | Path | Purpose | Success |
| --- | --- | --- | --- |
| `POST` | `/players` | Create a player | `201 Created` |
| `GET` | `/players` | List player statistics | `200 OK` |
| `GET` | `/players/{playerId}/games?page=1` | Get a player's paginated game history | `200 OK` |

Create player:

```json
{
  "playerName": "Alice"
}
```

Player names must be 1–15 characters after trimming and may contain letters, numbers, and spaces.

Player game history uses a 1-based `page` query parameter. The response contains the games and pagination information. The default page is `1`.

### Rooms

| Method | Path | Purpose | Success |
| --- | --- | --- | --- |
| `POST` | `/rooms` | Create a room | `201 Created` |
| `GET` | `/rooms?roomKey={roomKey}` | Look up a room using its room key | `200 OK` |
| `POST` | `/rooms/{roomId}/join` | Join a waiting room; joining starts the game when the second player joins | `200 OK` |
| `GET` | `/rooms/{roomId}` | Retrieve room/game information for watching | `200 OK` |
| `POST` | `/rooms/{roomId}/leave` | Close a waiting or finished room | `204 No Content` |
| `GET` | `/rooms/{roomId}/score` | Retrieve room score totals | `200 OK` |
| `POST` | `/rooms/{roomId}/rematch` | Request or accept a rematch | `200 OK` or `201 Created` |

Create room:

```json
{
  "hostPlayerId": "<player-uuid>"
}
```

Join room:

```json
{
  "playerId": "<player-uuid>"
}
```

Leave room:

```json
{
  "playerId": "<player-uuid>"
}
```

Request or accept a rematch:

```json
{
  "gameId": "<finished-game-uuid>",
  "playerId": "<player-uuid>"
}
```

Both players must request a rematch for the same latest finished game before a new game starts. A successful first request returns `200 OK`; when the rematch starts, the response is `201 Created`.

### Games

| Method | Path | Purpose | Success |
| --- | --- | --- | --- |
| `POST` | `/games/{gameId}/moves` | Submit a move | `200 OK` |
| `POST` | `/games/{gameId}/end` | Forfeit/end a game | `200 OK` |
| `GET` | `/games/{gameId}/replay` | Retrieve the game's moves in replay order | `200 OK` |

Save move:

```json
{
  "playerId": "<player-uuid>",
  "symbol": "X",
  "location": 4
}
```

End game (forfeit):

```json
{
  "playerId": "<player-uuid>"
}
```

Replay returns the game ID and an ordered list of moves. Each move view contains its move number, player ID, symbol, board location, and save timestamp.

Example response shape:

```json
{
  "gameId": "<game-uuid>",
  "moves": [
    {
      "moveNumber": 1,
      "playerId": "<player-uuid>",
      "symbol": "X",
      "location": 4,
      "savedAt": "2026-12-31T10:00:00Z"
    }
  ]
}
```

### Game rules

- The first player (room host) is assigned `X`; the second player (guest) is assigned `O`.
- `X` moves first.
- Board locations are numbered `0` through `8` in row-major order:

```text
0 | 1 | 2
---------
3 | 4 | 5
---------
6 | 7 | 8
```

- A move is rejected if the game has ended, the player is not part of the game, the supplied symbol does not match the player's assigned symbol, it is not that player's turn, or the selected cell is occupied.
- A location outside `0`–`8` fails request validation.
- A win or draw completes the game. Forfeiting awards the win to the opponent.
- Replay is read-only and returns the saved moves in their original order.

## Live updates (STOMP over WebSocket)

Connect a STOMP client to:

```text
/ws
```

Subscribe to the following destinations:

| Destination | Contents |
| --- | --- |
| `/topic/rooms/{roomId}` | Game state updates, including game start and changed game state |
| `/topic/rooms/{roomId}/rematch` | Rematch request notifications |
| `/topic/rooms/{roomId}/errors` | Rejected move notifications containing `playerId` and `message` |

Moves are submitted through the REST endpoint `POST /api/v1/games/{gameId}/moves`. The backend publishes game updates to the room topic after relevant game changes.

## Error responses

Request validation and application errors are handled centrally and returned as structured error responses. Common cases include:

| Status | Meaning / examples |
| --- | --- |
| `400 Bad Request` | Malformed JSON, invalid request fields, invalid UUID or parameter |
| `404 Not Found` | Player, room, or game does not exist |
| `409 Conflict` | Conflicting room/game operation, such as an already-ended game or a room that cannot be joined |
| `422 Unprocessable Entity` | A move is structurally valid but violates a game rule, such as wrong turn, symbol mismatch, or occupied cell |
| `500 Internal Server Error` | Unexpected server-side error |

The exact status for a business exception follows its exception handler mapping.

## Persistence

The application stores records as flat text files. Paths are configured in `src/main/resources/application.properties`:

```properties
game.history.paths.games=./records/games
game.history.paths.players=./records/players
game.history.paths.rooms=./records/rooms
game.history.paths.moves=./records/moves
game.history.paths.scores=./records/scores
```

| Path | Contents |
| --- | --- |
| `records/players/{playerId}_info.txt` | Player name, status, current room ID, and game IDs |
| `records/rooms/{roomId}.txt` | Room key, status, host/guest IDs, current game ID, rematch state, and creation timestamp |
| `records/games/{gameId}_info.txt` | Room ID, host/guest IDs, status, board, next symbol, winner, end reason, and timestamps |
| `records/moves/{gameId}.txt` | Move history for a game |
| `records/scores/{roomId}_score.txt` | Host wins, guest wins, and draws |

Missing values are represented by `-`. Player game IDs are separated by `|`. The board uses `:` to represent empty cells. Move history is ordered by turn number.

Room scores are recalculated from completed and forfeited games and saved when changed. A rematch creates a new game rather than resetting the previous game. On startup, unfinished game/room state can be reconciled from saved moves and scores are refreshed.

Writes are coordinated within one application instance and go directly to the configured files. This file-based persistence is not a substitute for a multi-instance transactional database.

**Important:** Back up existing `records/` data before changing persistence layouts or running a migration. The current layout does not automatically convert files from the previous layout.

## Postman

Import the collection:

```text
postman/TicTacToe.postman_collection.json
```

Set the collection's `baseUrl` variable to the running application URL if needed:

```text
http://localhost:8081
```

Run the requests in a logical order:

1. Health
2. Players
3. Rooms
4. Join and Watch
5. Game Moves
6. End Game, Score, and Rematch
7. Replay

Some requests depend on IDs returned by earlier setup requests. Run the relevant setup requests before dependent requests.
