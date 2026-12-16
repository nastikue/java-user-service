# user-service

A small **Spring Boot** REST API that manages users (name, email, birth date, and address). The app uses a classic **controller → service → repository** layout, persists data with **JPA and H2**, and exposes JSON under `/api/users`.

# Getting Started

### Reference Documentation
For further reference, please consider the following sections:

* [Official Gradle documentation](https://docs.gradle.org)
* [Spring Boot Gradle Plugin Reference Guide](https://docs.spring.io/spring-boot/4.2.0/gradle-plugin)
* [Create an OCI image](https://docs.spring.io/spring-boot/4.2.0/gradle-plugin/packaging-oci-image.html)

### Additional Links
These additional references should also help you:

* [Gradle Build Scans – insights for your project's build](https://scans.gradle.com#gradle)

## Tech stack

| Piece | Choice |
|--------|--------|
| Framework | Spring Boot **4.1.2** (`webmvc`, `data-jpa`, `validation`) |
| Java | **25** (Gradle toolchain) |
| Database | **H2** file database in development (`./data/userdb`); in-memory for tests |
| Build | Gradle with Spring dependency management |

The H2 console is enabled at `/h2-console` for local development (`web-allow-others: false`).

## Architecture

```mermaid
flowchart LR
  Client --> UserController
  UserController --> UserService
  UserService --> UserRepository
  UserRepository --> H2[(H2 / app_users table)]
  UserExceptionHandler -.-> UserController
```

| Package | Responsibility |
|---------|------------------|
| `controller` | `UserController`, `UserExceptionHandler` — HTTP and API error mapping |
| `service` | `UserService`, `service.exception` — business rules and transactions |
| `repository` | `UserRepository`, `User`, `Address` entities — persistence (Spring Data JPA) |
| `model` | Request/response records shared by controller and service |

Dependency direction: **controller → service → repository** (DTOs sit beside the layers, not below repository).

## Domain model

The `User` entity includes `firstName`, `lastName`, `email`, `birthDate` (persisted), a lazy `@OneToOne` to `Address`, and audit timestamps (`createdAt` / `updatedAt`). 

`Address` is stored in `user_address` (street, city, state/region, postal code, ISO **country** code).

**Countries:** The `country` table is synced on startup and on a cron schedule (UTC) from a REST Countries **v3.1-compatible** JSON endpoint. URL and schedule come from environment variables `COUNTRIES_API_URL` and `COUNTRIES_SYNC_CRON` (see Configuration). Address `country` must be a known **ISO 3166-1 alpha-2** code (e.g. `UA`). Responses include `countryCode` and `countryName`.

**N+1 avoidance:** `address` is `FetchType.LAZY`. `UserRepository.findAll()` and `findById()` use `@EntityGraph(attributePaths = "address")` so listing or loading a user fetches addresses in the same query (join), not one query per row.

## WebSocket AI live chat

Backend-only live chat: clients open a WebSocket, pick one of five **domains**, then send user messages. The server keeps **session-scoped** transcript memory and replies via Spring AI (**Ollama**). Compact protocol reference: **[docs/chat-websocket-api.md](docs/chat-websocket-api.md)**.

| Item | Value |
|------|--------|
| WebSocket | `ws://localhost:8080/ws/chat` (`app.chat.websocket-path`) |
| Domains REST | `GET /api/chat/domains` |
| AI | Spring AI 2.1 Ollama (`OLLAMA_BASE_URL`, optional `OLLAMA_CHAT_MODEL`) |
| Memory | H2 tables `chat_conversation` / `chat_message` (file DB under `data/`) |

Run [Ollama](https://ollama.com) locally and pull a model (e.g. `ollama pull llama3.2:3b`) before `bootRun` for live replies; tests use a mocked `ChatModel`.

**Persistence:** Each chat gets a `sessionId` (UUID). Turns are stored in H2 so history survives disconnect and app restart. Save `sessionId` from `HELLO`, then after reconnect send `{"type":"HELLO","sessionId":"<uuid>"}` to load history (`HISTORY_SYNC`) and continue chatting. Domain is restored from DB; it cannot change after the first user message (`DOMAIN_LOCKED`).

### High-level architecture

```mermaid
sequenceDiagram
  participant Client
  participant WsHandler as ChatWebSocketHandler
  participant Session as ChatSessionStore
  participant Ai as AiChatService
  participant Ollama as SpringAI_ChatClient

  Client->>WsHandler: connect /ws/chat
  WsHandler->>Client: HELLO + domains
  Client->>WsHandler: SELECT_DOMAIN
  WsHandler->>Session: bind domain + history
  WsHandler->>Client: DOMAIN_ACK
  Client->>WsHandler: USER_MESSAGE
  WsHandler->>Session: append user turn
  WsHandler->>Ai: chat(sessionId)
  Ai->>Session: read full history
  Ai->>Ollama: system prompt + messages
  Ollama-->>Ai: assistant text
  Ai->>Session: append assistant turn
  WsHandler->>Client: BOT_MESSAGE + timestamp
```

- **REST discovery:** `GET /api/chat/domains` — same catalog as `HELLO`.
- **Transport:** raw JSON text frames on `/ws/chat` (no SockJS/STOMP in v1).
- **Connect:** server sends `HELLO` immediately after the WebSocket handshake.

### Domain catalog

| Id | Label | Scope |
|----|--------|--------|
| `ACCOUNT_HELP` | Account & registration | Sign-up, email verification, profile updates; points to `/api/auth/*` and `/api/users` |
| `ADDRESSES_COUNTRIES` | Addresses & countries | Address fields, ISO country codes, postal formats |
| `PET_CARE` | Pet care | Everyday care and nutrition (general terms); **not** veterinary advice |
| `DRIVING_RULES` | Driving & traffic rules | Signs, right-of-way, parking, speed limits; **educational only**, not legal advice |
| `GENERAL` | General | Short app-related Q&A; defers deep topics to a domain above |

`SELECT_DOMAIN` is required once per connection before `USER_MESSAGE`.

### Protocol (v1)

**Inbound (client → server)**

| Type | Fields |
|------|--------|
| `SELECT_DOMAIN` | `domain` (enum id) |
| `USER_MESSAGE` | `content` (string; alias `text`) |
| `HELLO` | optional refresh; optional `sessionId` to **resume** a persisted chat |

**Outbound (server → client)**

| Type | Fields |
|------|--------|
| `HELLO` | `sessionId`, `domains[]` `{id,label}` |
| `HISTORY_SYNC` | `sessionId`, `domain`, `messages[]` `{role, content, timestamp}` (last N messages) |
| `DOMAIN_ACK` | `domain` |
| `BOT_MESSAGE` | `content`, `timestamp` (ISO-8601 UTC) |
| `ERROR` | `code`, `text` |

Example sequence after connect:

1. (auto) `HELLO`
2. `{"type":"SELECT_DOMAIN","domain":"PET_CARE"}`
3. `{"type":"USER_MESSAGE","content":"How often should I feed an adult cat?"}`
4. `DOMAIN_ACK` then `BOT_MESSAGE`

**Limits:** All chat limits (`max-history-messages`, `max-history-sync-messages`, `max-user-message-chars`, `max-response-chars`, `messages-per-minute`) are defined under `app.chat` in [`src/main/resources/application.yml`](src/main/resources/application.yml). See [`docs/chat-websocket-api.md`](docs/chat-websocket-api.md) for what each property controls.

### Manual testing from the command line

Prerequisites: [Ollama](https://ollama.com) running with a pulled chat model (default `llama3.2:3b`), app running (`.\gradlew.bat bootRun`), and [wscat](https://github.com/websockets/wscat) (`npm install -g wscat`). PowerShell, CMD, and Git Bash do not ship an interactive WebSocket REPL—**wscat** is the documented default for all three.

**1. Start Ollama and the app (PowerShell)**

```powershell
ollama pull llama3.2:3b
# optional: $env:OLLAMA_CHAT_MODEL = "qwen2.5:3b"
cd c:\projects\java\java-user-service
.\gradlew.bat bootRun
```

**2. List domains**

| Shell | Command |
|-------|---------|
| **PowerShell** | `Invoke-RestMethod http://localhost:8080/api/chat/domains` |
| **CMD** | `curl http://localhost:8080/api/chat/domains` |
| **Git Bash** | `curl http://localhost:8080/api/chat/domains` |

**3. Connect and chat (same in PowerShell, CMD, Git Bash)**

```text
wscat -c ws://localhost:8080/ws/chat
```

Expect a `HELLO` JSON frame with `sessionId` and five `domains`. Then paste one JSON object per line:

```json
{"type":"SELECT_DOMAIN","domain":"DRIVING_RULES"}
```

```json
{"type":"USER_MESSAGE","content":"What does a yield sign mean?"}
```

Expect `DOMAIN_ACK`, then `BOT_MESSAGE` with `content` and `timestamp`. Send another `USER_MESSAGE` on the same connection to verify in-connection memory.

**4. Resume after disconnect (wscat)**

Copy `sessionId` from the first `HELLO`, exit wscat, reconnect, then send:

```json
{"type":"HELLO","sessionId":"550e8400-e29b-41d4-a716-446655440000"}
```

Expect another `HELLO` (same id), then `HISTORY_SYNC` with prior messages. Send `USER_MESSAGE` without `SELECT_DOMAIN` if domain was already chosen.

**Troubleshooting**

- `USER_MESSAGE` before `SELECT_DOMAIN` → `ERROR` with code `DOMAIN_REQUIRED`.
- Ollama not running or model not pulled → `ERROR` with code `AI_ERROR` (check logs; `curl http://localhost:11434/api/tags`).
- Wrong model name → match `ollama list` with `OLLAMA_CHAT_MODEL` / `spring.ai.ollama.chat.model`.
- Too many messages → `RATE_LIMIT`.
- Unknown `sessionId` on resume → `SESSION_NOT_FOUND`.
- `SELECT_DOMAIN` after chat started → `DOMAIN_LOCKED`.

## REST API

Base URL: `http://localhost:8080/api/users`

| Method | Path | Status | Behavior |
|--------|------|--------|----------|
| `GET` | `/api/users` | 200 | List **email-verified** users only |
| `GET` | `/api/users/{id}` | 200 / 404 | Get one verified user by id |
| `POST` | `/api/users` | 201 | Create (`CreateUserRequest`); **unverified** until email confirmed |
| `PUT` | `/api/users/{id}` | 200 / 404 | Update (`UpdateUserRequest`) |
| `DELETE` | `/api/users/{id}` | 204 / 404 | Delete by id |

`UserResponse` includes user fields, `emailVerified`, and a nested `address` object.

Create and update bodies are validated (`@Valid`): names, email, `birthDate` (not in the future), and nested address fields.

### Registration (email confirmation)

Base URL: `http://localhost:8080/api/auth`

| Method | Path | Status | Behavior |
|--------|------|--------|----------|
| `POST` | `/api/auth/register` | 202 | Self-service signup (`RegisterRequest` + password); sends Gmail confirmation link |
| `GET` | `/api/auth/confirm?token={uuid}` | 200 | Activates account (`emailVerified=true`) |

Flow:

1. Client `POST /api/auth/register` with profile, address, and `password` (min 8 chars).
2. Service stores the user as **unverified**, creates a token (default TTL 24h), and emails a link: `{public-base-url}/api/auth/confirm?token=...`.
3. User opens the link; the account becomes visible on `GET /api/users`.

`POST /api/users` also creates an **unverified** user (no password) and sends the same confirmation email (or logs the link when Gmail is not configured). There is no bypass for email verification.

## Business rules

Implemented in `UserService`:

- **Duplicate email** — Before create, and on update when the email changes, `existsByEmailIgnoreCase` is checked. A conflict raises `DuplicateEmailException` → HTTP **409 Conflict**.
- **Missing user** — Lookups, update, and delete when the id does not exist raise `UserNotFoundException` → HTTP **404 Not Found**.
- **Transactions** — The service class is `@Transactional(readOnly = true)`; `create`, `update`, and `delete` use `@Transactional` for writes.

Email uniqueness is enforced in application code (case-insensitive) and with a unique column on the entity.

## Error handling

`UserExceptionHandler` (`@RestControllerAdvice`) returns `ProblemDetail`:

| HTTP status | Cause |
|-------------|--------|
| 404 | User not found |
| 409 | Duplicate email |
| 400 | Bean validation; invalid confirmation token |
| 410 | Expired confirmation token |
| 503 | Gmail not configured or send failed |

## Configuration

**Runtime** (`src/main/resources/application.yml`):

- Server port **8080**
- File-backed H2: `jdbc:h2:file:./data/userdb`
- JPA `ddl-auto: update`, SQL logging with formatting
- **Gmail SMTP** (`spring.mail.*`): `smtp.gmail.com:587` with STARTTLS
- **Registration** (`app.registration.*`): `public-base-url`, `verification-token-ttl`, `gmail.from-address`
- **Country sync** — `COUNTRIES_API_URL`, `COUNTRIES_SYNC_CRON` (process environment; Spring maps them into `app.countries.*`)

### Country sync (environment)

| Variable | Maps to | Default when unset |
|----------|---------|---------------------|
| `COUNTRIES_API_URL` | `app.countries.api-url` | v3.1-compatible mirror URL (see `application.yml`) |
| `COUNTRIES_SYNC_CRON` | `app.countries.sync.schedule-cron` | `0 0 0 * * *` (daily at 00:00 UTC) |

```powershell
$env:COUNTRIES_API_URL = "https://pw-d20261017a29.plainwork-apps.workers.dev/v3.1/all?fields=name,cca2,cca3"
$env:COUNTRIES_SYNC_CRON = "0 0 0 * * *"
./gradlew bootRun
```

cmd.exe: `set COUNTRIES_API_URL=...` before starting the app.

### Gmail (local)

Create a [Google App Password](https://myaccount.google.com/apppasswords) for the mailbox you send from, then set:

```powershell
$env:GMAIL_USERNAME = "you@gmail.com"
$env:GMAIL_APP_PASSWORD = "your-16-char-app-password"
./gradlew bootRun
```

`GMAIL_USERNAME` is used for both `spring.mail.username` and `app.registration.gmail.from-address`. If these are empty, registration returns **503** when sending mail.

Override the link host when not on localhost:

```yaml
app:
  registration:
    public-base-url: https://api.example.com
```

**Tests** (`src/test/resources/application-test.yml`, profile `test`):

- In-memory H2, `create-drop` schema

## Running the application

Change into the project directory first (`java-user-service`); the wrapper is only there, not in the parent `java` folder.

**Git Bash, WSL, macOS, Linux** — use the shell wrapper (do not type bare `gradlew.bat` in bash):

```bash
cd java-user-service
./gradlew bootRun
```

**Windows PowerShell or CMD** — from `java-user-service`:

```bat
.\gradlew.bat bootRun
```

If bash says `command not found` for `gradlew.bat`, you are usually in the wrong directory or omitted `./` / `.\` before the script name.

Data survives restarts in `./data/userdb` because of the file datasource.

### Reset local H2 after schema changes

With `ddl-auto: update`, Hibernate can add tables/columns but **cannot always fix bad data**. If you renamed tables (e.g. `app_address` → `user_address`), see **500** on `/api/users` after adding registration columns (`email_verified`), or errors like **foreign key constraint violation** on `address_id`, stop the app and delete the local database files, then start again:

```bash
rm -f data/userdb.mv.db data/userdb.trace.db
```

PowerShell:

```powershell
Remove-Item -Force data\userdb.mv.db, data\userdb.trace.db -ErrorAction SilentlyContinue
```

Hibernate will recreate an empty schema on the next `bootRun`.

### Check the server is running

In a **second** terminal (keep `bootRun` running in the first):

```bash
curl http://localhost:8080/api/users
```

You should get `[]` or a JSON list of users (HTTP 200).

- API: http://localhost:8080/api/users
- H2 console: http://127.0.0.1:8080/h2-console — JDBC URL: `jdbc:h2:file:./data/userdb;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE`, user `sa`, empty password. Start `bootRun` from **`java-user-service`** so `./data/userdb` resolves correctly. Use **127.0.0.1** (not only `localhost`) if the browser refuses the connection.

## Creating users from the terminal

Start the app with `bootRun`. Every new account must **confirm email** before it appears on `GET /api/users`.

| Flow | Endpoint | Password in JSON |
|------|----------|------------------|
| Self-service | `POST /api/auth/register` | Required (min 8 chars) |
| API create (no password) | `POST /api/users` | Omit (`password` is not stored here) |

Both return the user as **unverified** until you call `GET /api/auth/confirm?token=...` (link from email, or from server log when Gmail is unset).

Use a **unique** `email` on each create. On success **201** / **202** includes `emailVerified: false` until confirmation.

### Request body (reference)

```json
{
  "firstName": "Jane",
  "lastName": "Doe",
  "email": "jane@example.com",
  "birthDate": "1994-11-24",
  "address": {
    "street": "123 Main St",
    "city": "Kyiv",
    "stateOrRegion": "Kyiv Oblast",
    "postalCode": "01001",
    "country": "UA"
  }
}
```

`birthDate` is ISO-8601 (`YYYY-MM-DD`). `stateOrRegion` may be omitted or set to `null` if not used.

### Git Bash, WSL, macOS, Linux

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jane",
    "lastName": "Doe",
    "email": "jane@example.com",
    "birthDate": "1994-11-24",
    "address": {
      "street": "123 Main St",
      "city": "Kyiv",
      "stateOrRegion": "Kyiv Oblast",
      "postalCode": "01001",
      "country": "UA"
    }
  }'
```

List users:

```bash
curl http://localhost:8080/api/users
```

### Windows CMD

Use one line (CMD does not handle multi-line `-d` the same way as Bash):

```bat
curl -X POST http://localhost:8080/api/users -H "Content-Type: application/json" -d "{\"firstName\":\"Jane\",\"lastName\":\"Doe\",\"email\":\"jane@example.com\",\"birthDate\":\"1994-11-24\",\"address\":{\"street\":\"123 Main St\",\"city\":\"Kyiv\",\"stateOrRegion\":\"Kyiv Oblast\",\"postalCode\":\"01001\",\"country\":\"UA\"}}"
```

### Windows PowerShell

In PowerShell, `curl` is often an alias for `Invoke-WebRequest`. Use **`curl.exe`** for the same syntax as above, or:

```powershell
$body = @{
  firstName = "Jane"
  lastName  = "Doe"
  email     = "jane@example.com"
  birthDate = "1994-11-24"
  address   = @{
    street        = "123 Main St"
    city          = "Kyiv"
    stateOrRegion = "Kyiv Oblast"
    postalCode    = "01001"
    country       = "UA"
  }
} | ConvertTo-Json -Depth 3

Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/users `
  -ContentType "application/json" -Body $body
```

List users:

```powershell
Invoke-RestMethod http://localhost:8080/api/users
```

### Common errors

| HTTP status | Typical cause |
|-------------|----------------|
| Connection refused | App not running or wrong port |
| **409** | Email already registered — use another `email` |
| **400** | Validation failed (bad email, `birthDate` in the future, missing address fields, unknown country code) |

## Tests

```bash
./gradlew test
```

| Test | Purpose |
|------|---------|
| `UserServiceApplicationTests` | Smoke test that the Spring context loads |
| `UserControllerIntegrationTest` | `MockMvc` integration test: create user (201), list users (200), assert JSON fields |
| `ChatWebSocketIntegrationTest` | HELLO → SELECT_DOMAIN → USER_MESSAGE; resume via HELLO `sessionId` + `HISTORY_SYNC`; mocked `ChatModel` |
| `ChatMemoryServiceTest` | H2 persistence: create, append turns, load, empty delete |
| `DomainPromptProviderTest` | Domain-specific system prompts |

## Design notes

**Strengths:** Clear layering, records for API contracts, centralized exception handling, integration coverage for the main happy path.

**Possible extensions (not implemented):** Pagination on list endpoints, partial update (PATCH), authentication, a production database instead of H2, and broader tests (404, 409, validation failures).