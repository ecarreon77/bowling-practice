# Practice Problem: Bowling Game REST API

**Suggested time:** 60 minutes (core), +20 minutes (stretch)
**Stack:** Java 21, Spring Boot 3.5, Maven

You are given a Spring Boot skeleton for a ten-pin bowling score tracker. Complete the
model, service and controller so that all tests in `src/test` pass.

## 1. REST endpoints

Implement the following in `GameController`. The four endpoint methods are already stubbed with
their mappings and `ResponseEntity` return types, and each returns `501 Not Implemented` until you fill
in the body. Keep the signatures as they are.

| Method | Path | Behaviour | Success | Errors |
|---|---|---|---|---|
| `POST` | `/games` | Creates a new game | `201 Created`, `Location: /games/{id}`, body = new game | – |
| `GET` | `/games` | Returns all games | `200 OK`, JSON array | – |
| `GET` | `/games/{id}` | Returns one game | `200 OK` | `404 Not Found` if no such game |
| `POST` | `/games/{id}/roll/{pins}` | Calls `GameService.roll(String id, int pins)`, adds the roll, returns the updated game | `200 OK` | `404 Not Found` if no such game |

**All endpoints must return `ResponseEntity`.**

## 2. Sample requests and responses

All samples below were produced by the reference solution. `id` values are random UUIDs. Everything
else must match.

### 2.1 Create a game: `POST /games`

There is no request body.

```http
POST /games
```

```http
HTTP/1.1 201 Created
Location: /games/f52cf017-01bc-4a28-bea8-aa8db6543e34
Content-Type: application/json

{
  "id": "f52cf017-01bc-4a28-bea8-aa8db6543e34",
  "rolls": [],
  "score": 0,
  "complete": false
}
```

### 2.2 Roll: `POST /games/{id}/roll/{pins}`

There is no request body. `{pins}` is the number of pins knocked down by this roll. Every
successful call returns `200 OK` with the whole updated game. `score` is a **running** score, so
bonus rolls not yet thrown count as 0.

**An ordinary roll.** 7 pins in frame 1:

```http
POST /games/f52cf017-01bc-4a28-bea8-aa8db6543e34/roll/7
```

```json
{
  "id": "f52cf017-01bc-4a28-bea8-aa8db6543e34",
  "rolls": [7],
  "score": 7,
  "complete": false
}
```

**A spare.** 3 more pins, so frame 1 is a spare (7 + 3). Its bonus (the next roll) is not known yet:

```http
POST /games/f52cf017-01bc-4a28-bea8-aa8db6543e34/roll/3
```

```json
{
  "id": "f52cf017-01bc-4a28-bea8-aa8db6543e34",
  "rolls": [7, 3],
  "score": 10,
  "complete": false
}
```

**A strike.** 10 pins in frame 2. Frame 1 is now 10 + 10 = 20, and frame 2 is 10 so far:

```http
POST /games/f52cf017-01bc-4a28-bea8-aa8db6543e34/roll/10
```

```json
{
  "id": "f52cf017-01bc-4a28-bea8-aa8db6543e34",
  "rolls": [7, 3, 10],
  "score": 30,
  "complete": false
}
```

**Paying off the strike.** Frame 3 is 4 then 2. Frame 2 becomes 10 + 4 + 2 = 16 and frame 3 is 6,
so the score is 20 + 16 + 6 = 42:

```http
POST /games/f52cf017-01bc-4a28-bea8-aa8db6543e34/roll/4
```

```json
{
  "id": "f52cf017-01bc-4a28-bea8-aa8db6543e34",
  "rolls": [7, 3, 10, 4],
  "score": 38,
  "complete": false
}
```

```http
POST /games/f52cf017-01bc-4a28-bea8-aa8db6543e34/roll/2
```

```json
{
  "id": "f52cf017-01bc-4a28-bea8-aa8db6543e34",
  "rolls": [7, 3, 10, 4, 2],
  "score": 42,
  "complete": false
}
```

**A finished game.** 12 strikes in a row, including the two 10th-frame bonus rolls:

```http
POST /games/91578436-668c-47fa-96b6-353cefc24668/roll/10
```

```json
{
  "id": "91578436-668c-47fa-96b6-353cefc24668",
  "rolls": [10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10],
  "score": 300,
  "complete": true
}
```

### 2.3 Get one game: `GET /games/{id}`

```http
GET /games/f52cf017-01bc-4a28-bea8-aa8db6543e34
```

```http
HTTP/1.1 200 OK
Content-Type: application/json

{
  "id": "f52cf017-01bc-4a28-bea8-aa8db6543e34",
  "rolls": [7, 3, 10, 4, 2],
  "score": 42,
  "complete": false
}
```

### 2.4 Get all games: `GET /games`

The order of games in the array is not guaranteed.

```http
GET /games
```

```http
HTTP/1.1 200 OK
Content-Type: application/json

[
  {
    "id": "91578436-668c-47fa-96b6-353cefc24668",
    "rolls": [10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10],
    "score": 300,
    "complete": true
  },
  {
    "id": "dc500260-3ce1-42ee-bcda-25bb2a790c4f",
    "rolls": [],
    "score": 0,
    "complete": false
  },
  {
    "id": "f52cf017-01bc-4a28-bea8-aa8db6543e34",
    "rolls": [7, 3, 10, 4, 2],
    "score": 42,
    "complete": false
  }
]
```

With no games, the response is `200 OK` with `[]`.

### 2.5 Error responses

| Request | Status | Body |
|---|---|---|
| `GET /games/does-not-exist` | `404 Not Found` | empty |
| `POST /games/does-not-exist/roll/5` | `404 Not Found` | empty |
| `POST /games/{id}/roll/11`, or a negative number (stretch) | `400 Bad Request` | empty |
| `POST /games/{id}/roll/5` after a 6 in the same frame, more than 10 pins in one frame (stretch) | `400 Bad Request` | empty |
| `POST /games/{id}/roll/1` after the game is complete (stretch) | `400 Bad Request` | empty |
| `POST /games/{id}/roll/abc` | `400 Bad Request` | Spring's default error JSON (`timestamp`, `status`, `error`, `path`) |

The empty bodies come from `ResponseEntity.notFound().build()` and `ResponseEntity.badRequest().build()`.
The `/roll/abc` case is rejected by Spring before your controller runs, because `pins` is an `int`.

The getters on `Game` (`getId`, `getRolls`, `getScore`, `isComplete`) produce this JSON. Do not
rename them.

## 3. Service layer

Implement `GameService`:

- `Game create()` creates a game with a unique id (a UUID is fine) and stores it in memory.
- `List<Game> findAll()`
- `Optional<Game> findById(String id)`
- `Game roll(String id, int pins)` throws `GameNotFoundException` if the id is unknown.

The controller must delegate to the service. The tests mock the service and verify that
`roll(id, pins)` is called with the values from the URL.

## 4. Scoring rules (`Game.getScore()`)

- A game has 10 frames. In each frame the player gets up to two rolls to knock down 10 pins.
- **Open frame:** frame score = pins knocked down.
- **Spare** (all 10 pins in two rolls): 10 + the next **one** roll.
- **Strike** (all 10 pins on the first roll): 10 + the next **two** rolls. The frame ends immediately.
- **10th frame:** a spare earns one bonus roll and a strike earns two. Bonus rolls count only
  toward the 10th frame's bonus.
- The score is a **running** score: bonus rolls not yet thrown count as 0.
- A perfect game (12 strikes) scores 300.

`isComplete()` returns true once all 10 frames, plus any 10th-frame bonus rolls, have been
thrown.

## 5. Stretch (tests tagged `stretch`)

`POST /games/{id}/roll/{pins}` returns `400 Bad Request` when:

- `pins` is outside 0–10
- the roll would knock down more pins than are standing in the frame (e.g. 6 then 5)
- the game is already complete

`Game.roll` throws `IllegalArgumentException` for the first two cases and
`IllegalStateException` for the third.

## Running the tests

```bash
mvn test                              # everything
mvn test -DexcludedGroups=stretch     # core requirements only
mvn test -Dtest=GameScoringTest       # one class
```

## Things graders commonly check

- The `Location` header is **exactly** `/games/{id}`, not an absolute URL.
- Unknown ids return 404 from **both** `GET /games/{id}` and the roll endpoint, not a 500.
- Return types are `ResponseEntity<...>`, not bare objects with `@ResponseStatus`. `GameControllerContractTest`
  checks the return type of every endpoint, so returning `Game` directly fails even when the HTTP response looks right.
- The controller calls `roll(String id, int pins)` on the service. It does not modify
  `Game` directly.
