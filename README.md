# Sporty Jackpot Service

A Spring Boot backend service that manages jackpot contributions and rewards via Kafka-driven bet processing.

---

## Tech Stack

| Layer        | Technology                        |
|--------------|-----------------------------------|
| Language     | Java 17                           |
| Framework    | Spring Boot 3                     |
| Messaging    | Apache Kafka                      |
| Database     | H2 (in-memory)                    |
| Build tool   | Gradle                            |
| Docs         | SpringDoc OpenAPI (Swagger UI)    |

---

## Architecture Overview

```
POST /api/v1/bets
        │
        ▼
  BetController
        │
        ▼
   BetService.publishBet()
        │
        ▼
  JackpotBetProducer ──────► Kafka Topic: jackpot-bets
                                        │
                                        ▼
                              JackpotBetConsumer
                                        │
                                        ▼
                              BetService.processBet()
                                        │
                              ContributionStrategyFactory
                              ├── FixedContributionStrategy
                              └── VariableContributionStrategy
                                        │
                                        ▼
                              JackpotContribution (DB)

POST /api/v1/rewards/evaluate
        │
        ▼
 RewardController
        │
        ▼
  RewardService.evaluateReward()
        │
        ▼
  RewardStrategyFactory
  ├── FixedRewardStrategy
  └── VariableRewardStrategy
        │
        ▼
  JackpotReward (DB) + Jackpot pool reset
```

### Design Patterns Used

- **Strategy Pattern** — contribution and reward logic are pluggable. Adding a new type only requires a new class and one switch arm in the factory.
- **Factory Pattern** — `ContributionStrategyFactory` and `RewardStrategyFactory` resolve the correct strategy at runtime based on the jackpot's configuration.
- **Optimistic Locking** — `@Version` on the `Jackpot` entity prevents lost updates under concurrent bet processing.
- **Idempotency** — bets use their `betId` as the natural primary key; duplicate messages from Kafka are silently skipped.

---

## How to Run

### 1. Start Kafka

Make sure Docker Desktop is running, then:

```bash
docker compose up -d
```

### 2. Run the Application

```bash
./gradlew bootRun
```

Or run `JackpotApplication.java` directly from IntelliJ.

The service starts on **http://localhost:8080**

### 3. Seed Data

Two jackpots are pre-seeded automatically on startup via `data.sql`:

| ID | Name             | Contribution Type | Reward Type |
|----|------------------|-------------------|-------------|
| 1  | Mega Jackpot     | FIXED (5%)        | FIXED (20% chance) |
| 2  | Dynamic Jackpot  | VARIABLE          | VARIABLE    |

---

## API Reference

### Swagger UI

```
http://localhost:8080/swagger-ui/index.html
```

### H2 Console

```
http://localhost:8080/h2-console
```

JDBC URL: `jdbc:h2:mem:jackpotdb` | Username: `sa` | Password: *(empty)*

---

### POST /api/v1/bets — Publish a bet

Publishes a bet to the `jackpot-bets` Kafka topic. The consumer picks it up asynchronously and contributes to the jackpot pool.

```bash
curl -X POST http://localhost:8080/api/v1/bets \
  -H "Content-Type: application/json" \
  -d '{"betId":"BET-001","userId":"USER-1","jackpotId":1,"betAmount":100}'
```

**Response:**
```
200 OK
"Bet published to Kafka successfully"
```

**Validation errors (400):**
- `betId` or `userId` blank
- `jackpotId` null
- `betAmount` less than 0.01

**Conflict (409):** same `betId` submitted twice.

---

### POST /api/v1/rewards/evaluate — Evaluate jackpot reward

Checks whether a contributing bet wins the jackpot. On a win, the full pool is awarded and the jackpot resets to its initial value.

```bash
curl -X POST http://localhost:8080/api/v1/rewards/evaluate \
  -H "Content-Type: application/json" \
  -d '{
    "betId": "BET-001"
  }'
```

**Winning response (200):**
```json
{
  "winner": true,
  "rewardAmount": 105.00,
  "message": "Congratulations! Jackpot won"
}
```

**Losing response (200):**
```json
{
  "winner": false,
  "rewardAmount": 0,
  "message": "Better luck next time"
}
```

**Not Found (404):** `betId` does not exist (bet was not processed yet).

**Conflict (409):** reward already evaluated for this `betId`.

---

## End-to-End Testing Steps

### Step 1 — Publish a bet to Jackpot 1 (Fixed)

```bash
curl -X POST http://localhost:8080/api/v1/bets \
  -H "Content-Type: application/json" \
  -d '{"betId":"BET-001","userId":"USER-1","jackpotId":1,"betAmount":100}'
```

Wait ~1 second for Kafka consumer to process it, then open the H2 console and verify:
- `BET` table has a row for `BET-001`
- `JACKPOT_CONTRIBUTION` table has a row with `CONTRIBUTION_AMOUNT = 5.00`
- `JACKPOT` table shows `POOL_AMOUNT = 105.00` for jackpot 1

### Step 2 — Evaluate the reward

```bash
curl -X POST http://localhost:8080/api/v1/rewards/evaluate \
  -H "Content-Type: application/json" \
  -d '{"betId":"BET-001"}'
```

If a winner: `JACKPOT_REWARD` table has a record and jackpot `POOL_AMOUNT` resets to `100.00`.

### Step 3 — Test idempotency (duplicate bet)

```bash
curl -X POST http://localhost:8080/api/v1/bets \
  -H "Content-Type: application/json" \
  -d '{"betId":"BET-001","userId":"USER-1","jackpotId":1,"betAmount":100}'
```

Expected: `409 Conflict` — "Bet already processed: BET-001"

### Step 4 — Test unknown jackpot

```bash
curl -X POST http://localhost:8080/api/v1/bets \
  -H "Content-Type: application/json" \
  -d '{"betId":"BET-999","userId":"USER-1","jackpotId":999,"betAmount":100}'
```

Expected: bet is published to Kafka but the consumer logs a warning and drops it silently (no crash, no retry loop).

### Step 5 — Test Variable jackpot (Jackpot 2)

```bash
curl -X POST http://localhost:8080/api/v1/bets \
  -H "Content-Type: application/json" \
  -d '{"betId":"BET-002","userId":"USER-2","jackpotId":2,"betAmount":100}'
```

With pool starting at 200: contribution = max(2, 10 - (200 * 0.001)) = max(2, 9.8) = 9.8% → **9.80**

Verify in `JACKPOT_CONTRIBUTION`: `CONTRIBUTION_AMOUNT = 9.80`, `CURRENT_JACKPOT_AMOUNT = 209.80`.

### Step 6 — Validation test

```bash
curl -X POST http://localhost:8080/api/v1/bets \
  -H "Content-Type: application/json" \
  -d '{"betId":"","userId":"USER-1","jackpotId":1,"betAmount":-10}'
```

Expected: `400 Bad Request` — "Validation failed"

---

## Configuration Reference

| Property | Default | Description |
|---|---|---|
| `jackpot.testing.force-win` | `false` | Set `true` in dev/test to guarantee every reward evaluation is a win |
| `spring.kafka.bootstrap-servers` | `localhost:9092` | Kafka broker address |

To enable force-win locally without changing `application.yml`, pass it as an env var:

```bash
JACKPOT_TESTING_FORCE_WIN=true ./gradlew bootRun
```

---

## Running Tests

```bash
./gradlew test
```

Test coverage focuses on the core business logic — the contribution and reward strategy implementations, which are pure unit tests with no infrastructure dependencies.
