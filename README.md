# RelayFlow

RelayFlow is an omnichannel customer messaging platform with developer-grade workflow automation. Telegram is the first adapter, WhatsApp Business Cloud API support has started, and Instagram is planned. The core model is channel-agnostic.

Contributions are welcome — see [`CONTRIBUTING.md`](CONTRIBUTING.md), and [`ROADMAP.md`](ROADMAP.md) for planned work.

## Repository Layout

```text
apps/
  api/        Java 21 + Spring Boot backend
  web/        Next.js frontend (inbox, settings, workflow builder)
  marketing/  Next.js marketing site (static export, GitHub Pages)
packages/
  contracts/  Shared OpenAPI spec and JSON schemas
  plugin-api/ Interfaces that plugins implement
plugins/      Official plugins: Anthropic, OpenAI-compatible, transcription, local disk storage
docs/
  codebase-components.md  Living architecture reference
infra/
  docker/     Local infrastructure notes and config
hooks/
  pre-commit  Git pre-commit hook (lint, typecheck, format, tests)
```

## Local Development

Prerequisites:

- Java 21
- Maven 3.9+
- Node.js 20+
- Docker

Start infrastructure:

```bash
# Core (postgres + redis)
docker compose up -d dev-postgres dev-redis

# Core + Ollama (self-hosted LLM, pulls llama3.2 on first run)
docker compose --profile dev --profile ollama up -d
```

Build the plugin API and the official plugins once, and again after changing them. `make plugins` installs the modules into your local Maven repository and copies the plugin JARs to `apps/api/plugins`, where the API loads them:

```bash
make plugins
```

Flyway is disabled at runtime, so migrations do not run automatically when the API starts. Run migrations manually before starting the API against a fresh or changed database:

```bash
cd apps/api
mvn flyway:migrate \
  -Dflyway.url=jdbc:postgresql://localhost:5432/relayflow \
  -Dflyway.user=relayflow \
  -Dflyway.password=relayflow
```

Set a credential encryption key (required — the API refuses to start without it):

```bash
export RELAYFLOW_ENCRYPTION_KEY=$(openssl rand -base64 32)
```

Run the API:

```bash
cd apps/api
mvn spring-boot:run
```

Logs are human-readable by default. For structured logs, set `LOG_FORMAT` to `json` (Datadog and most log agents), `ecs` (Elastic), `gelf` (Graylog), or `logfmt` (Loki):

```bash
LOG_FORMAT=json mvn spring-boot:run
```

Enable Google login locally:

```bash
export GOOGLE_AUTH_ENABLED=true
export GOOGLE_CLIENT_ID=your-google-client-id
export GOOGLE_CLIENT_SECRET=your-google-client-secret
export RELAYFLOW_WEB_BASE_URL=http://localhost:3000
```

Per-channel-account Telegram bots are registered with a generated `secret_token` and verified automatically via the `X-Telegram-Bot-Api-Secret-Token` header.

Configure this redirect URI in Google Cloud:

```text
http://localhost:3000/backend/login/oauth2/code/google
```

Run the web app:

```bash
cd apps/web
npm install
npm run dev
```

The browser only talks to the web app: requests to `/backend/*` are forwarded to the API at `RELAYFLOW_API_INTERNAL_URL` (default `http://localhost:8080`), so the session cookie belongs to the web app's domain.

The first account created on a fresh instance goes through instance bootstrap (`/setup` in the web app), not the normal signup form — see [Authentication](#authentication) below.

## Self-Hosting

RelayFlow is free and open source, distributed as a self-hosted Docker Compose stack — see
[`docs/self-hosting.md`](docs/self-hosting.md) for the production deployment guide, and the
root `docker-compose.yml`'s `prod` profile (`docker compose --profile prod up -d`) for the
stack itself.

## API Reference

### Health

- `GET /health`

### Authentication

- `GET  /auth/me`
- `GET  /auth/bootstrap-status`
- `POST /auth/bootstrap`
- `POST /auth/signup`
- `POST /auth/login`
- `POST /auth/login/2fa`
- `POST /auth/reset-password/{token}` — set a new password from a link generated via `/profile/request-password-reset` or by a workspace manager
- `POST /auth/logout`
- `GET  /oauth2/authorization/google`
- `GET  /login/oauth2/code/google`

RelayFlow is single-tenant-per-instance: the first account on a fresh instance is created via `POST /auth/bootstrap` (gated by `userRepository.count() == 0`, checked with `GET /auth/bootstrap-status`), which creates the administrator and their workspace in one step with no email verification round-trip. Every account after that requires a valid workspace invite token — `POST /auth/signup` takes `inviteToken` and reuses invite-acceptance validation, so there is no open public signup endpoint. The app supports email/password login, Google OAuth, and TOTP two-factor login.

Each instance has one administrator, who runs every workspace. A workspace can have any number of managers, who can do everything in it except add, change or remove managers, and members, who have individual permissions. Where this list says "manager", the administrator is included.

There is no self-service "change password" form — a password only ever changes via a single-use reset link (`PasswordResetToken`, 1 hour expiry), requested from the profile page (`POST /profile/request-password-reset`) or generated by a workspace manager for a member (`POST /workspaces/{workspaceId}/members/{memberId}/reset-password`), and consumed via `POST /auth/reset-password/{token}`.

### Profile

- `GET    /profile`
- `PATCH  /profile`
- `POST   /profile/request-password-reset` — emails the current user a password reset link
- `POST   /profile/2fa/setup`
- `POST   /profile/2fa/enable`
- `POST   /profile/2fa/disable`

### Messaging

- `GET    /workspaces`
- `POST   /workspaces` — administrator only
- `PATCH  /workspaces/{workspaceId}`
- `PUT    /workspaces/{workspaceId}/contact-field-definitions` — define the workspace's custom contact field schema; requires `CONTACT_FIELDS_WRITE` permission or manager role
- `PUT    /workspaces/{workspaceId}/contact-tag-definitions` — define the workspace's contact tags and their allowed values; removing a value contacts still have returns `409`; requires `CONTACT_FIELDS_WRITE` permission or manager role
- `PUT    /workspaces/{workspaceId}/contact-access` — `{"contactAccess": "ALL" | "WHITELIST", "phoneRegion": "US"}`; manager only
- `GET    /workspaces/{workspaceId}/provider-settings` — the workspace's chat model, transcription, and storage plugins and models, next to the instance defaults and the installed plugins
- `PUT    /workspaces/{workspaceId}/provider-settings` — `{"llmProvider", "llmModels", "transcriptionProvider", "transcriptionModels", "storageProvider"}`, where null means the instance default; manager only
- `GET    /workspaces/{workspaceId}/whitelist` — whitelisted phone numbers; manager only
- `POST   /workspaces/{workspaceId}/whitelist` — `{"phoneNumbers": [...]}`; numbers are stored in international format, already-listed ones are skipped, and any invalid number fails the request with `400`; manager only
- `DELETE /workspaces/{workspaceId}/whitelist/{entryId}` — manager only
- `GET    /workspaces/{workspaceId}/members`
- `POST   /workspaces/{workspaceId}/members`
- `PATCH  /workspaces/{workspaceId}/members/{memberId}` — manager only; only the administrator can add, change or remove managers
- `DELETE /workspaces/{workspaceId}/members/{memberId}`
- `POST   /workspaces/{workspaceId}/members/{memberId}/reset-password` — manager-only; emails the member a password reset link
- `PUT    /administrator?userId={userId}` — administrator only; transfers the instance and every workspace to another user, and the previous administrator stays as a manager of every workspace they were in
- `GET    /workspaces/{workspaceId}/invites`
- `POST   /workspaces/{workspaceId}/invites`
- `DELETE /workspaces/{workspaceId}/invites/{inviteId}`
- `GET    /invites/{token}`
- `POST   /invites/{token}/accept`
- `GET    /channel-accounts?workspaceId={workspaceId}`
- `POST   /channel-accounts`
- `POST   /channel-accounts/{id}/disconnect?workspaceId={workspaceId}` — sets the channel to `DISABLED`; reversible via reconnect. Requires `CHANNELS_WRITE`.
- `DELETE /channel-accounts/{id}?workspaceId={workspaceId}` — permanently removes the channel; conversations and message history are preserved. Requires `CHANNELS_DELETE`.
- `POST   /channel-accounts/{id}/reconnect?workspaceId={workspaceId}`
- `GET    /contacts?workspaceId={workspaceId}`
- `POST   /contacts`
- `GET    /contacts/{id}?workspaceId={workspaceId}` — `customFields` merges explicitly-stored values with auto-derived reserved values (e.g. phone from a WhatsApp identity)
- `PATCH  /contacts/{id}/custom-fields?workspaceId={workspaceId}` — requires `CONTACT_FIELDS_WRITE` permission or manager role
- `PATCH  /contacts/{id}/tags?workspaceId={workspaceId}` — sets or clears contact tags; requires `CONTACT_FIELDS_WRITE` permission or manager role
- `POST   /contacts/{id}/merge?workspaceId={workspaceId}`
- `DELETE /contacts/{id}?workspaceId={workspaceId}` — also deletes the contact's identities, conversations, and messages; requires `CONTACTS_DELETE` permission or manager role
- `POST   /external-identities`
- `POST   /conversations`
- `GET    /conversations?workspaceId={workspaceId}`
- `GET    /conversations/{id}?workspaceId={workspaceId}`
- `PATCH  /conversations/{id}?workspaceId={workspaceId}` — change the status; closing cancels the conversation's running or waiting workflow runs
- `PATCH  /conversations/{id}/assignee?workspaceId={workspaceId}` — assign or unassign (`assigneeId: null`) a conversation to a workspace member.
- `GET    /conversations/{id}/messages?workspaceId={workspaceId}` — a voice message has an `audio` object (`mimeType`, `durationSeconds`, `stored`, `transcriptionStatus`) and its transcript as `text`
- `POST   /conversations/{id}/messages?workspaceId={workspaceId}`
- `GET    /conversations/{id}/messages/{messageId}/audio?workspaceId={workspaceId}` — the stored recording of a voice message

### Integrations

- `GET    /workspaces/{workspaceId}/api-keys`
- `POST   /workspaces/{workspaceId}/api-keys`
- `DELETE /workspaces/{workspaceId}/api-keys/{keyId}`
- `GET    /workspaces/{workspaceId}/secrets` — list a workspace's named secrets (names only, never values)
- `POST   /workspaces/{workspaceId}/secrets` — create a secret
- `PUT    /workspaces/{workspaceId}/secrets/{secretId}` — replace a secret's value; the old value can't be recovered
- `DELETE /workspaces/{workspaceId}/secrets/{secretId}`

All secret endpoints require `SECRETS_WRITE` permission or manager role. Reference a secret in a workflow's HTTP Request node (URL, headers, or body) or a knowledge source (URL or headers) as `{{secrets.NAME}}` — the decrypted value is resolved only at request time and never appears in the workflow definition, a run log, or an API response.

- `GET    /workspaces/{workspaceId}/hooks` — list the workspace's custom hooks
- `GET    /workspaces/{workspaceId}/hooks/built-in` — list the built-in hooks (email, phone number, number, whole number, date, web address)
- `POST   /workspaces/{workspaceId}/hooks` — create a custom hook; rejects an expression FEEL can't parse
- `PUT    /workspaces/{workspaceId}/hooks/{hookId}` — update a custom hook; applies immediately to every workflow and AI agent using it
- `DELETE /workspaces/{workspaceId}/hooks/{hookId}` — refused with 409 while a workflow or AI agent still uses the hook
- `POST   /workspaces/{workspaceId}/hooks/test` — evaluate an unsaved expression against a sample value

Listing hooks requires workspace membership; the other hook endpoints require `WORKFLOWS_WRITE` permission or manager role. Hooks are [FEEL](https://docs.camunda.io/docs/components/modeler/feel/what-is-feel/) expressions evaluated by Camunda's `feel-engine`, with Java calls from expressions disabled and a 2-second evaluation timeout. An open-ended Ask Question node can use one (`validationHook`) to validate and transform the contact's reply. A rejected voice reply is first converted by the workspace's chat model, then checked again. A reply that's still rejected is answered with the hook's error message and asked again, up to the node's attempt limit, after which the run follows the node's `invalid` branch.

- `GET    /workspaces/{workspaceId}/webhooks` — list every webhook configured for the workspace
- `POST   /workspaces/{workspaceId}/webhooks` — create a new webhook
- `PUT    /workspaces/{workspaceId}/webhooks/{webhookId}` — update a webhook's URL, enabled state, or subscribed event types
- `DELETE /workspaces/{workspaceId}/webhooks/{webhookId}`
- `POST   /workspaces/{workspaceId}/webhooks/{webhookId}/rotate-secret` — generates a new HMAC secret and returns it once; it can't be retrieved again after this response

All webhook endpoints require `WEBHOOKS_WRITE` permission or manager role. A workspace can have any number of webhooks, each with its own URL and event subscriptions.

Public API requests authenticate with `X-Api-Key`:

- `GET  /public/v1/conversations`
- `GET  /public/v1/conversations/{id}`
- `GET  /public/v1/conversations/{id}/messages`
- `POST /public/v1/conversations/{id}/messages` — sends an outbound message; a closed conversation stays closed
- `PUT  /public/v1/contacts/{id}/tags` — sets contact tags, e.g. `{"kyc_status": "verified"}`; `null` clears a tag; an undefined tag returns `UNKNOWN_TAG` and a value outside its allowed list returns `INVALID_TAG_VALUE`
- `POST /public/v1/broadcasts` — sends one message to up to 1000 conversations, e.g. `{"message": "Hi {{firstName}}", "reference": "agm-2026", "recipients": [{"conversationId": "…", "variables": {"firstName": "Ade"}}]}`; a recipient can name a `contactId` instead; returns `202` straight away and sends about 10 messages a second; the same `reference` returns the existing broadcast
- `GET  /public/v1/broadcasts/{id}` — status (`SENDING` or `COMPLETED`) and counts of pending, sent, failed and skipped recipients
- `GET  /public/v1/broadcasts/{id}/recipients` — each recipient's status, with the reason for a failed or skipped one

Every public API error is [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) problem details (`application/problem+json`). Branch on `code`; `detail` says what went wrong:

```json
{
  "type": "/problems/conversation-not-found",
  "title": "Conversation not found",
  "status": 404,
  "detail": "Conversation not found",
  "instance": "/public/v1/conversations/6f1c…",
  "code": "CONVERSATION_NOT_FOUND"
}
```

| `code` | Status | When |
| --- | --- | --- |
| `INVALID_REQUEST` | 400 | A field fails validation, the body isn't valid JSON, or a parameter has the wrong type |
| `UNKNOWN_TAG` / `INVALID_TAG_VALUE` | 400 | The tag isn't defined, or the value isn't in its allowed list |
| `MISSING_API_KEY` / `INVALID_API_KEY` | 401 | No `X-Api-Key` header, or the key is unknown, revoked, or expired |
| `CONVERSATION_NOT_FOUND` / `CONTACT_NOT_FOUND` | 404 | No such conversation or contact in the key's workspace |
| `RESOURCE_NOT_FOUND` | 404 | Any other record the request needs is missing |
| `ENDPOINT_NOT_FOUND` | 404 | No endpoint at that path |
| `METHOD_NOT_ALLOWED` | 405 | The endpoint doesn't support that HTTP method; see the `Allow` header |
| `CONVERSATION_LOCKED` | 409 | A workflow is handling the conversation |
| `UNSUPPORTED_MEDIA_TYPE` | 415 | The body isn't `application/json` |
| `RATE_LIMITED` | 429 | Too many requests; retry after the `Retry-After` header's seconds |
| `INTERNAL_ERROR` | 500 | Something failed on the server |
| `CHANNEL_DELIVERY_FAILED` | 502 | Telegram or WhatsApp didn't accept the message |

The rest of the API keeps its `{"message", "timestamp"}` error body.

### Workflows

- `GET    /workflows?workspaceId={workspaceId}`
- `POST   /workflows`
- `GET    /workflows/{id}?workspaceId={workspaceId}`
- `PATCH  /workflows/{id}?workspaceId={workspaceId}`
- `DELETE /workflows/{id}?workspaceId={workspaceId}`
- `GET    /workflows/{id}/runs?workspaceId={workspaceId}` — paginated run history.
- `GET    /workflows/{id}/runs/{runId}?workspaceId={workspaceId}` — run detail with per-step input/output snapshots.

### Telegram

- `POST /telegram/webhook/{channelAccountId}`

Each channel account has a dedicated bot token; the webhook verifies the `X-Telegram-Bot-Api-Secret-Token` header before processing the payload.

### WhatsApp

- `GET  /whatsapp/webhook/{channelAccountId}`
- `POST /whatsapp/webhook/{channelAccountId}`

The `GET` path handles Meta webhook verification using the channel account's stored verify token. The `POST` path receives WhatsApp Business Cloud API message events.

### AI Agent

- `GET    /workspaces/{workspaceId}/ai-agent-configs` — list every named AI agent config in the workspace
- `POST   /workspaces/{workspaceId}/ai-agent-configs` — create a new agent config; requires `AI_AGENT_WRITE` permission or manager role
- `PUT    /workspaces/{workspaceId}/ai-agent-configs/{configurationId}` — update a config; requires `AI_AGENT_WRITE`
- `DELETE /workspaces/{workspaceId}/ai-agent-configs/{configurationId}` — requires `AI_AGENT_WRITE`. Deleting the current default promotes another remaining config to default, if any exist.
- `POST   /workspaces/{workspaceId}/ai-agent-configs/{configurationId}/set-default` — mark this config as the workspace's default; requires `AI_AGENT_WRITE`
- `GET    /workspaces/{workspaceId}/channel-accounts/{channelAccountId}/ai-agent-config` — which config a channel is assigned to (`configurationId: null` means it uses the workspace default)
- `PUT    /workspaces/{workspaceId}/channel-accounts/{channelAccountId}/ai-agent-config` — assign a config to a channel, or `null` to revert it to the workspace default; requires `AI_AGENT_WRITE`
- `GET    /workspaces/{workspaceId}/conversations/{conversationId}/ai-draft` — get active AI draft for a conversation
- `POST   /workspaces/{workspaceId}/conversations/{conversationId}/ai-draft/send` — send the draft as an outbound message; optional `{ text }` body sends a human-edited version instead of the draft's own wording
- `DELETE /workspaces/{workspaceId}/conversations/{conversationId}/ai-draft` — discard the draft
- `POST   /workspaces/{workspaceId}/conversations/{conversationId}/ai-draft/trigger-workflow/{workflowId}` — approve and execute an AI-suggested workflow (DRAFT_ONLY mode); validates the workflow ID is in `suggestedActions`, discards the draft, and starts the workflow
- `GET    /workspaces/{workspaceId}/conversations/{conversationId}/agent-workflows` — the published workflows of the conversation's AI agent
- `POST   /workspaces/{workspaceId}/conversations/{conversationId}/agent-workflows/{workflowId}/run` — start one of them when the agent couldn't pick it; clears the escalation and discards any draft. 409 when the conversation is closed, a workflow is already running or waiting, or the agent is replying
- `GET    /workspaces/{workspaceId}/knowledge-sources` — list the workspace's knowledge sources
- `POST   /workspaces/{workspaceId}/knowledge-sources` — create a source: a `name`, a GET `url`, `headers`, and `cacheSeconds` (0–3600, default 60)
- `PUT    /workspaces/{workspaceId}/knowledge-sources/{sourceId}` — update a source
- `DELETE /workspaces/{workspaceId}/knowledge-sources/{sourceId}` — renaming or deleting is refused with 409 while an agent's knowledge base uses the source
- `GET    /workspaces/{workspaceId}/knowledge-sources/{sourceId}/fields` — fetch a source (through its cache) and list its field paths with their current values
- `POST   /workspaces/{workspaceId}/knowledge-sources/test` — fetch an unsaved URL and headers once and return the response
- `POST   /workspaces/{workspaceId}/knowledge-sources/preview` — fill a knowledge text with live values

Knowledge source endpoints require `AI_AGENT_WRITE` permission or manager role. A knowledge base question or answer can include a value from a source's JSON response as `{{sources.NAME.path}}`, such as `{{sources.rates.usd}}` or `{{sources.branches[0].city}}`. The value is fetched each time the agent replies, reusing a response for the source's `cacheSeconds`, with a 5-second timeout. A value that can't be fetched reaches the agent as `(unavailable)`, and the agent is told not to guess it. The URL and headers can use `{{secrets.NAME}}`.

### SSE

- `GET /sse/workspace/{workspaceId}` — real-time event stream for the inbox

Events pushed: `message.created`, `conversation.updated`, `ai.draft.created`, `ai.escalated`.

## AI Agent Configuration

The AI agent is off by default. Enable it per workspace in **Settings → AI Agent**.

### LLM provider

LLM providers are [plugins](docs/plugins.md). The API image ships two official ones: **Anthropic** (`ANTHROPIC`) and **OpenAI-compatible** (`OPENAI_COMPATIBLE`) — any API that speaks OpenAI's chat completions format (OpenAI, Groq, OpenRouter, Together, DeepSeek, Mistral, Ollama, vLLM, LM Studio, …). Install another plugin to use a different provider; its ID goes in the Redis keys below.

Each workspace chooses its provider and model in **Settings → Providers** (managers only). An agent left on "Workspace default" (the default for a new agent) follows that choice; an agent can also be pinned to a specific provider from its settings.

A workspace that hasn't chosen a provider uses the instance default, a Redis key. Switch it at any time without restarting:

```bash
redis-cli SET platform:llm:provider 'OPENAI_COMPATIBLE'
redis-cli SET platform:llm:provider 'ANTHROPIC'
```

Nothing is chosen for you. With no provider from the agent, the workspace, or this key, the AI agent doesn't reply and hands conversations to a person. Every provider also needs a model, from **Settings → Providers** or the model keys below (a workspace's own model wins). A plugin whose environment variables are missing shows as "not configured" there, and the API logs `Plugin provider isn't configured` at startup.

The former values `OPENAI`, `GROQ`, `OLLAMA` and `OPENROUTER` are still accepted and mean `OPENAI_COMPATIBLE`.

### Anthropic

```bash
export ANTHROPIC_API_KEY=sk-ant-...
redis-cli SET 'platform:llm:anthropic:model' 'claude-haiku-4-5'
```

### OpenAI-compatible

Set the API's base URL (including `/v1`) and key as env vars, then choose the model in Redis — there's no default, so the provider fails until it's set:

```bash
export OPENAI_COMPATIBLE_BASE_URL=https://api.groq.com/openai/v1
export OPENAI_COMPATIBLE_API_KEY=gsk_...
redis-cli SET 'platform:llm:openai-compatible:model' 'llama-3.3-70b-versatile'
redis-cli SET platform:llm:provider 'OPENAI_COMPATIBLE'
```

| Provider | `OPENAI_COMPATIBLE_BASE_URL` | Example model | Notes |
|---|---|---|---|
| Groq | `https://api.groq.com/openai/v1` | `llama-3.3-70b-versatile` | Free tier with daily limits, very fast. Keys at [console.groq.com](https://console.groq.com) |
| OpenRouter | `https://openrouter.ai/api/v1` | `openai/gpt-4o-mini` | One key for hundreds of models — see [openrouter.ai/models](https://openrouter.ai/models). `:free` models are heavily rate-limited |
| OpenAI | `https://api.openai.com/v1` | `gpt-4o-mini` | |
| Ollama | `http://localhost:11434/v1` | `llama3.2` | Self-hosted, no key — leave `OPENAI_COMPATIBLE_API_KEY` empty |

The model must support JSON output (`response_format: json_object`). On OpenRouter, RelayFlow asks to be routed only to hosts that support it, so a model with no such host fails (and the conversation is escalated) instead of replying in a format the agent can't read. Pick a general-purpose chat model — speech, embedding, and safety-classifier models won't work.

Changing the URL or key needs a restart; changing the model in Redis takes effect on the next message.

### Ollama (self-hosted, free)

Ollama is included in `docker-compose.yml` as an opt-in profile:

```bash
# Starts postgres + redis + ollama; pulls llama3.2 automatically (~2 GB on first run)
docker compose --profile dev --profile ollama up -d
```

Or install it directly (`brew install ollama`, then `ollama serve` and `ollama pull llama3.2`). Either way, point the OpenAI-compatible provider at it:

```bash
export OPENAI_COMPATIBLE_BASE_URL=http://localhost:11434/v1
redis-cli SET 'platform:llm:openai-compatible:model' 'llama3.2'
redis-cli SET platform:llm:provider 'OPENAI_COMPATIBLE'
```

The default `llama3.2` pull is a small (~3B) model; larger local models or a hosted provider follow the agent's instructions more reliably.

### Voice messages

Voice notes and audio files from Telegram and WhatsApp are downloaded, stored, and transcribed by plugins. The API image ships a transcription plugin for any OpenAI-format speech-to-text API (`OPENAI_COMPATIBLE`) and a storage plugin that writes to a folder (`LOCAL_DISK`). A transcribed voice note reaches workflows and the AI agent like a text message, and the inbox plays the recording next to its transcript. Without a transcript, the voice note waits in the inbox for a person to reply.

Point the transcription plugin at a speech-to-text API. It uses the OpenAI-compatible LLM settings when these are unset:

```bash
export OPENAI_COMPATIBLE_TRANSCRIPTION_BASE_URL=https://api.groq.com/openai/v1
export OPENAI_COMPATIBLE_TRANSCRIPTION_API_KEY=gsk_...
redis-cli SET 'platform:transcription:openai-compatible:model' 'whisper-large-v3-turbo'
```

Recordings are saved under `RELAYFLOW_STORAGE_DIRECTORY` (the API image uses `/app/data/storage`, a Docker volume). Nothing is transcribed or stored until a provider is chosen, in **Settings → Providers** or for every workspace in Redis:

```bash
redis-cli SET platform:transcription:provider 'OPENAI_COMPATIBLE'
redis-cli SET platform:storage:provider 'LOCAL_DISK'
```

Recordings over 25 MB are not downloaded.

## Git Hooks

The repository includes `hooks/pre-commit`. It runs:

- Backend Java formatting check: `mvn spotless:check -Pdevelopment`
- Backend unit tests: `mvn test`
- Frontend lint: `npm run lint`
- Frontend typecheck: `npm run typecheck`
- Frontend format check: `npm run format:check`
- Frontend unit/component tests: `npm run test`
- Marketing lint, typecheck, format check, and unit tests (`apps/marketing`)

Install with:

```bash
mvn install -Pdevelopment
```

## Tests

### Frontend

```bash
cd apps/web
npm run test          # unit / component tests (pre-commit)
npm run test:watch    # watch mode
```

Playwright end-to-end tests should be added later for the inbox and workflow builder flows. Keep them out of pre-commit; run in CI or a pre-push hook.

### Backend

Run from the repository root; this builds the plugin API and the official plugins too.

```bash
mvn install -Pdevelopment          # lightweight tests, no Docker needed
mvn verify -Pintegration-test      # full integration tests against PostgreSQL (requires Docker)
```
