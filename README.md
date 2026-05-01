# VirtualChat Backend Platform

Production-grade backend foundation for a WhatsApp + Zoom + Live Streaming + SOS emergency communication platform.

## 1. Folder Structure

```text
.
├── .env
├── docker-compose.yml
├── api-gateway/
│   ├── Dockerfile
│   └── nginx.conf
├── backend/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/virtualchat/
│       │   ├── VirtualChatApplication.java
│       │   ├── auth/
│       │   ├── call/
│       │   ├── chat/
│       │   ├── common/
│       │   ├── config/
│       │   ├── mediaadapter/
│       │   ├── notification/
│       │   ├── sos/
│       │   └── user/
│       └── resources/application.yml
├── mediasoup-service/
│   ├── Dockerfile
│   ├── package.json
│   └── src/index.js
├── coturn/
│   ├── Dockerfile
│   └── turnserver.conf
├── redis/
│   └── Dockerfile
├── postgres/
│   └── Dockerfile
└── db/init/01-init.sql
```

## 2. Architecture Overview

### Modular Monolith + Dedicated Media Plane

- API Gateway: Nginx routes HTTP/WebSocket and media API traffic.
- Backend Core (Spring Boot):
	- Auth Module: JWT access + refresh token lifecycle
	- User Module: profile and emergency contact management
	- Chat Module: 1:1/group messaging, read receipts, typing events, offline delivery
	- Call Module: room creation and live-stream viewer tracking
	- SOS Module: one-tap SOS incident + emergency fan-out
	- Notification Module: event-driven notification payload emission (FCM-ready)
	- Media Adapter Module: ICE server and mediasoup integration metadata
- Media SFU Service (Node.js + mediasoup): worker/router/transports/producers/consumers
- Data Layer:
	- PostgreSQL for users, rooms, messages, incidents, tokens
	- Redis for pub/sub and notification fan-out channel
- TURN/STUN Layer: coturn for NAT traversal

### Security

- Stateless JWT auth
- Access and refresh token rotation
- Role-based access with `USER` / `ADMIN`
- Method-level role checks on admin endpoints

## 3. Feature Mapping

### Authentication & Authorization

- Register/login/refresh/logout endpoints
- `Authorization: Bearer <accessToken>` for protected APIs
- Refresh token persistence and revocation

### Chat System (WhatsApp-like)

- 1:1 and group rooms (`/api/chat/rooms`)
- Message persistence (`chat_messages`)
- Read receipts (`/api/chat/messages/{id}/read`)
- Typing indicators (STOMP `/app/chat/typing` -> `/topic/chat/{roomId}/typing`)
- Media metadata messages (type `MEDIA`, metadata JSON string)
- Offline delivery (`/api/chat/offline`) marks `SENT -> DELIVERED`

### Real-Time Calls (WebRTC Signaling)

- Signaling over WebSocket STOMP (`/app/signal`)
- SDP offer/answer + ICE candidate payload relay via `signalType` + `payload`
- Group call room support via room-key topics

### SOS Emergency System

- One-tap trigger (`POST /api/sos/trigger`)
- Auto-create call room of type `SOS`
- Auto-join notification to emergency contacts

### Live Streaming

- Room type `LIVE_STREAM`
- Viewer join/leave tracking with live counts
- Video-only mode supported with `audioEnabled=false`

### Notifications

- Event-driven payload creation per event type
- Redis pub/sub channel per user (`notifications:{username}`)
- Payload schema is FCM-ready

## 4. WebSocket Endpoints

### Backend STOMP Endpoints

- Connect: `/ws/chat` and `/ws/signal`
- App destinations:
	- `/app/chat/send`
	- `/app/chat/typing`
	- `/app/signal`
- Subscriptions:
	- `/topic/chat/{roomId}`
	- `/topic/chat/{roomId}/typing`
	- `/topic/signal/{roomKey}`
	- `/queue/signal/{username}`

### mediasoup Service WebSocket

- Connect: `ws://<host>:3000/ws`
- Actions:
	- `join`
	- `createWebRtcTransport`
	- `connectWebRtcTransport`
	- `produce`
	- `consume`
	- `closeProducer`

## 5. TURN/STUN + ICE Config

coturn config in `coturn/turnserver.conf` includes long-term credentials:

- Username: `virtualchat`
- Password: `virtualchat-secret`
- Realm: `virtualchat.local`

ICE server response is available from `GET /api/media/ice` and follows:

```json
{
	"success": true,
	"message": "ICE servers fetched",
	"data": {
		"iceServers": [
			{ "urls": ["stun:coturn:3478"], "username": null, "credential": null },
			{ "urls": ["turn:coturn:3478"], "username": "virtualchat", "credential": "virtualchat-secret" }
		]
	}
}
```

## 6. Key API Samples

### Register

`POST /api/auth/register`

Request:

```json
{
	"username": "alice",
	"email": "alice@demo.com",
	"password": "StrongPass123"
}
```

Response:

```json
{
	"success": true,
	"message": "User registered",
	"data": {
		"accessToken": "...",
		"refreshToken": "...",
		"username": "alice",
		"role": "USER"
	}
}
```

### Login

`POST /api/auth/login`

```json
{
	"username": "alice",
	"password": "StrongPass123"
}
```

### Create Chat Room

`POST /api/chat/rooms`

```json
{
	"name": "family-group",
	"groupRoom": true,
	"memberIds": [2, 3, 4]
}
```

### Send Media Message Metadata

`POST /api/chat/messages`

```json
{
	"roomId": 1,
	"type": "MEDIA",
	"content": "holiday clip",
	"mediaMetadata": "{\"mimeType\":\"video/mp4\",\"size\":10485760,\"durationSec\":45}"
}
```

### Create Call Room

`POST /api/calls/rooms`

```json
{
	"type": "GROUP",
	"audioEnabled": true
}
```

### Create Live Stream Room (Video-only)

`POST /api/calls/rooms`

```json
{
	"type": "LIVE_STREAM",
	"audioEnabled": false
}
```

### Trigger SOS

`POST /api/sos/trigger`

Response includes:

```json
{
	"success": true,
	"message": "SOS triggered",
	"data": {
		"incidentKey": "sos-7f5b2ab47d",
		"callRoomKey": "sos-3cb0f011",
		"autoJoinedContacts": ["bob", "charlie"]
	}
}
```

## 7. Build and Run

### Prerequisites

- Docker Engine + Docker Compose v2

### Start Entire Platform

```bash
docker compose up --build
```

### Public Ports

- API Gateway: `8088`
- Backend: `8080`
- mediasoup REST/WS: `3000`
- coturn: `3478/tcp`, `3478/udp`
- mediasoup RTC: `40000-40100/tcp`, `40000-40100/udp`
- Redis: `6379`
- PostgreSQL: `5432`

### Health Checks

- Gateway: `GET http://localhost:8088/health`
- Backend media ICE endpoint: `GET http://localhost:8088/api/media/ice`
- mediasoup: `GET http://localhost:3000/health`

## 8. Service Implementation Pointers

- JWT and security config: `backend/src/main/java/com/virtualchat/config`
- Controllers/services/entities/repositories are separated per module under:
	- `backend/src/main/java/com/virtualchat/auth`
	- `backend/src/main/java/com/virtualchat/user`
	- `backend/src/main/java/com/virtualchat/chat`
	- `backend/src/main/java/com/virtualchat/call`
	- `backend/src/main/java/com/virtualchat/sos`
	- `backend/src/main/java/com/virtualchat/notification`
	- `backend/src/main/java/com/virtualchat/mediaadapter`
- mediasoup SFU logic: `mediasoup-service/src/index.js`

## 9. Notes for Production Hardening

- Replace default secrets in `.env`
- Use managed Postgres/Redis and persistent backup policies
- Add centralized logging and tracing (OpenTelemetry)
- Add rate limiting and WAF in front of gateway
- Move STOMP simple broker to dedicated broker for high fan-out
- Add TLS certificates for gateway, TURN over TLS (`5349`) and WSS
