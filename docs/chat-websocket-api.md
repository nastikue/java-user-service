# WebSocket AI chat API

Real-time assistant for the user-service app. Clients connect over WebSocket, pick a **domain** (topic), then exchange JSON text frames with a Spring AI–backed bot.

**Canonical spec:** [README — WebSocket AI live chat](../README.md#websocket-ai-live-chat) (architecture, domains, manual testing). This document is a compact protocol reference.

## Endpoint

| Item | Value |
|------|--------|
| URL | `ws://localhost:8080/ws/chat` (path from `app.chat.websocket-path`) |
| Subprotocol | Plain WebSocket text frames (UTF-8 JSON) |

REST helper: `GET /api/chat/domains` returns the same domain list as the `HELLO` frame.

On connect, the server sends **`HELLO` automatically** (no client frame required). Clients may send `HELLO` again to refresh the domain list.

## Frame types

| Type | Direction | Purpose |
|------|-----------|---------|
| `HELLO` | Server → client (on connect) or after client `HELLO` | `sessionId` + domain catalog |
| `SELECT_DOMAIN` | Client → server | Choose a domain id |
| `DOMAIN_ACK` | Server → client | Confirms domain selection |
| `USER_MESSAGE` | Client → server | User text (`content`; alias `text`) |
| `BOT_MESSAGE` | Server → client | Assistant reply (`content`, `timestamp` ISO-8601) |
| `ERROR` | Server → client | Validation or processing error (`code`, `text`) |

## Domains

| Id | Label |
|----|--------|
| `ACCOUNT_HELP` | Account & registration |
| `ADDRESSES_COUNTRIES` | Addresses & countries |
| `PET_CARE` | Pet care |
| `DRIVING_RULES` | Driving & traffic rules |
| `GENERAL` | General |

## Inbound JSON (client → server)

```json
{ "type": "SELECT_DOMAIN", "domain": "GENERAL" }
```

```json
{ "type": "USER_MESSAGE", "content": "How do I confirm my email?" }
```

Legacy alias (same as `content`):

```json
{ "type": "USER_MESSAGE", "text": "How do I confirm my email?" }
```

Optional refresh:

```json
{ "type": "HELLO" }
```

Unknown properties are ignored on inbound frames.

## Outbound JSON (server → client)

**HELLO**

```json
{
  "type": "HELLO",
  "sessionId": "550e8400-e29b-41d4-a716-446655440000",
  "domains": [
    { "id": "ACCOUNT_HELP", "label": "Account & registration" },
    { "id": "ADDRESSES_COUNTRIES", "label": "Addresses & countries" },
    { "id": "PET_CARE", "label": "Pet care" },
    { "id": "DRIVING_RULES", "label": "Driving & traffic rules" },
    { "id": "GENERAL", "label": "General" }
  ]
}
```

**DOMAIN_ACK**

```json
{ "type": "DOMAIN_ACK", "sessionId": "…", "domain": "GENERAL" }
```

**BOT_MESSAGE**

```json
{
  "type": "BOT_MESSAGE",
  "sessionId": "…",
  "content": "…",
  "timestamp": "2026-12-11T15:30:00.123Z"
}
```

**ERROR**

```json
{ "type": "ERROR", "sessionId": "…", "code": "DOMAIN_REQUIRED", "text": "Send SELECT_DOMAIN before USER_MESSAGE" }
```

Common error codes: `INVALID_JSON`, `MISSING_TYPE`, `UNKNOWN_DOMAIN`, `DOMAIN_REQUIRED`, `EMPTY_MESSAGE`, `MESSAGE_TOO_LONG`, `RATE_LIMIT`, `AI_ERROR`, `NO_SESSION`, `UNSUPPORTED_TYPE`.

## Limits (defaults)

Configured under `app.chat` in `application.yml`:

| Property | Default | Meaning |
|----------|---------|---------|
| `max-history-messages` | 50 | Turns kept per session |
| `max-user-message-chars` | 2000 | Max user message length |
| `max-response-chars` | 600 | Truncated assistant reply |
| `messages-per-minute` | 20 | Per-session rate limit |

## AI configuration

The service uses Spring AI **2.1** (`spring-ai-starter-model-ollama`) with `ChatClient` / `ChatModel` against a local **Ollama** server.

| Variable / property | Default | Meaning |
|---------------------|---------|---------|
| `OLLAMA_BASE_URL` / `spring.ai.ollama.base-url` | `http://localhost:11434` | Ollama API |
| `OLLAMA_CHAT_MODEL` / `spring.ai.ollama.chat.model` | `llama3.2:3b` | Model tag (must exist in `ollama list`) |
| `spring.ai.ollama.chat.num-predict` | `150` | Max generated tokens (brevity) |

No API key is required for local Ollama. See [README — WebSocket AI live chat](../README.md#websocket-ai-live-chat) for install and `wscat` testing.

## Manual testing

See [README — Manual testing from the command line](../README.md#manual-testing-from-the-command-line) for **wscat** flows in PowerShell, Windows CMD, and Git Bash.