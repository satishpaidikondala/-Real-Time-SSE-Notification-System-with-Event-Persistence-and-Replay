# Real-Time SSE Notification System with Event Persistence and Replay

A real-time notification service built with **Spring Boot 3**, **JPA**, and **PostgreSQL**, containerized with **Docker**. Uses **Server-Sent Events (SSE)** for unidirectional server-to-client communication with event persistence, subscription management, and automatic event replay for reconnecting clients.

## Architecture Overview

```
Client (Browser/curl)  <--SSE-->  Spring Boot App  <-->  PostgreSQL
                                       |
                          [In-Memory SseEmitter Map]
                          (tracks active connections
                           per channel for live broadcast)
```

- **SSE Stream**: Long-lived HTTP connections using Spring's `SseEmitter`
- **Event Persistence**: All events stored in `events` table for history and replay
- **Subscription Management**: `user_subscriptions` table maps users to channels
- **Event Replay**: Clients send `Last-Event-ID` header on reconnect to receive missed events
- **Heartbeat**: `:heartbeat` SSE comment sent every 30 seconds to keep connections alive
- **Broadcast**: Events pushed to all active subscribers on the target channel

## Prerequisites

- [Docker](https://docs.docker.com/get-docker/) and [Docker Compose](https://docs.docker.com/compose/install/)

## Quick Start

```bash
# Clone the repository
git clone <repo-url>
cd <project-directory>

# Build and start all services
docker-compose up --build
```

The application will be available at `http://localhost:8080`. The database is automatically seeded with sample data on first startup.

## Environment Variables

| Variable       | Description                  | Default                                                       |
|----------------|------------------------------|---------------------------------------------------------------|
| `DATABASE_URL` | PostgreSQL connection string | `postgresql://user:password@db:5432/eventsdb`                 |
| `PORT`         | Application port             | `8080`                                                        |

See `.env.example` for reference.

## API Endpoints

### Health Check

```
GET /health
```

### Publish Event

```
POST /api/events/publish
Content-Type: application/json

{
  "channel": "notifications",
  "eventType": "USER_NOTIFICATION",
  "payload": { "message": "Hello!" }
}
```

Response: `202 Accepted` (empty body)

### Subscribe to Channel

```
POST /api/events/channels/subscribe
Content-Type: application/json

{
  "userId": 1,
  "channel": "alerts"
}
```

Response: `201 Created`
```json
{ "status": "subscribed", "userId": 1, "channel": "alerts" }
```

### Unsubscribe from Channel

```
POST /api/events/channels/unsubscribe
Content-Type: application/json

{
  "userId": 1,
  "channel": "alerts"
}
```

Response: `200 OK`
```json
{ "status": "unsubscribed", "userId": 1, "channel": "alerts" }
```

### SSE Stream (Real-time events)

```
GET /api/events/stream?userId=1&channels=notifications,alerts
Headers:
  Last-Event-ID: <optional, for replay>
```

Response: `text/event-stream`

```text
id: 1
event: USER_NOTIFICATION
data: {"message":"Hello!"}

: heartbeat

```

### Event History (Paginated)

```
GET /api/events/history?channel=notifications&limit=5
GET /api/events/history?channel=notifications&afterId=10&limit=5
```

Response: `200 OK`
```json
{
  "events": [
    {
      "id": 1,
      "channel": "notifications",
      "eventType": "USER_NOTIFICATION",
      "payload": {},
      "createdAt": "2023-10-27T10:00:00Z"
    }
  ]
}
```

### Active Connections

```
GET /api/events/connections
```

Response: `200 OK`
```json
{ "activeConnections": 3 }
```

## Testing with curl

### Subscribe and Stream

```bash
# Subscribe user to a channel
curl -X POST http://localhost:8080/api/events/channels/subscribe \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "channel": "demo"}'

# Connect to SSE stream (run in terminal 1)
curl --no-buffer http://localhost:8080/api/events/stream?userId=1\&channels=demo

# Publish an event (run in terminal 2)
curl -X POST http://localhost:8080/api/events/publish \
  -H "Content-Type: application/json" \
  -d '{"channel": "demo", "eventType": "TEST", "payload": {"msg": "hello"}}'
```

### Test Event Replay

```bash
# Connect, note the last event ID, then disconnect (Ctrl+C)
curl --no-buffer http://localhost:8080/api/events/stream?userId=1\&channels=demo

# Reconnect with Last-Event-ID to replay missed events
curl --no-buffer -H "Last-Event-ID: 5" \
  http://localhost:8080/api/events/stream?userId=1\&channels=demo
```

## Project Structure

```
.
├── docker-compose.yml
├── Dockerfile
├── .env.example
├── pom.xml
├── submission.json
├── seeds/
│   └── init.sql
└── src/
    └── main/
        ├── java/com/sse/notification/
        │   ├── SseNotificationApplication.java
        │   ├── config/
        │   │   └── CorsConfig.java
        │   ├── controller/
        │   │   └── EventController.java
        │   ├── dto/
        │   │   ├── ErrorResponse.java
        │   │   ├── EventHistoryResponse.java
        │   │   ├── PublishRequest.java
        │   │   ├── SubscribeRequest.java
        │   │   └── SubscriptionResponse.java
        │   ├── model/
        │   │   ├── Event.java
        │   │   ├── UserSubscription.java
        │   │   └── UserSubscriptionId.java
        │   ├── repository/
        │   │   ├── EventRepository.java
        │   │   └── UserSubscriptionRepository.java
        │   └── service/
        │       ├── EventService.java
        │       └── SseManager.java
        └── resources/
            └── application.properties
```

## Database Schema

### `events` Table

| Column       | Type                     | Constraints                  |
|-------------|--------------------------|------------------------------|
| id          | BIGSERIAL                | PRIMARY KEY                  |
| channel     | VARCHAR(255)             | NOT NULL                     |
| event_type  | VARCHAR(255)             | NOT NULL                     |
| payload     | JSONB                    | NOT NULL                     |
| created_at  | TIMESTAMP WITH TIME ZONE | NOT NULL, DEFAULT NOW()      |

Index: `(channel, id)` for efficient replay lookups.

### `user_subscriptions` Table

| Column     | Type                     | Constraints                  |
|-----------|--------------------------|------------------------------|
| user_id    | INTEGER                  | NOT NULL, part of composite PK |
| channel    | VARCHAR(255)             | NOT NULL, part of composite PK |
| created_at | TIMESTAMP WITH TIME ZONE | NOT NULL, DEFAULT NOW()      |

Composite primary key: `(user_id, channel)` to prevent duplicate subscriptions.
