
# Quiz Socket 🎮

A real-time multiplayer quiz game built with **Spring Boot**, **WebSockets (STOMP)**, and **Java 17**.
Players join rooms, submit answers, and compete in timed challenges, all powered by a concurrent backend.

---

## 🎥 Live Demo

👉 **[ADD DEPLOYED URL HERE]**

*(Not deployed yet? See [Deployment](#-deployment) below.)*

---

## 🚀 Features
- Real-time quiz gameplay over WebSockets (STOMP + SockJS fallback)
- Room creation with shareable 6-character codes
- Timed questions with server-side scoring (client never decides correctness)
- Concurrency-safe answer handling, tested against 8 simultaneous duplicate submissions
- Extensible question bank (20 questions included, shuffled per room)

---

## 🛠 Tech Stack
- **Backend**: Spring Boot 3.2, Java 17
- **Messaging**: STOMP over WebSocket
- **Build Tool**: Maven
- **Frontend**: Static HTML/JS served from `src/main/resources/static`
- **Testing**: JUnit 5 + Mockito
- **Logging**: SLF4J

---

## 📂 Project Structure
src/main/java/com/quizsocket/
├── QuizSocketApplication.java   # Entry point
├── config/                      # WebSocket & scheduler configs
├── controller/                  # REST & WebSocket controllers
├── dto/                         # Data transfer objects
├── model/                       # Core domain models
└── service/                     # Game logic & question bank
src/test/java/com/quizsocket/service/
├── RoomServiceTest.java         # Room creation, join rules, code lookup
└── GameEngineTest.java          # Scoring, concurrency guards, timing
src/main/resources/
├── application.yml              # Config
└── static/index.html            # Frontend

---

## ⚙️ Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+

### Run Locally
```bash
mvn clean spring-boot:run
```

Visit `http://localhost:8080` in two browser tabs — create a room in one,
join with the code in the other, start the game from the host tab.

> **Join before Start.** Once a game begins, `POST /api/rooms/{code}/join`
> returns `409 Conflict` by design — no late-join or spectator mode yet.

### Run Tests
```bash
mvn test
```
17 tests: room-code generation and join rules, plus a concurrency test
proving 8 simultaneous duplicate answer submissions still score exactly once.

---

## 🌍 Deployment

**Recommended: Railway or Render.** Both run a persistent JVM process, which
this app needs for its in-memory WebSocket state — serverless platforms like
Vercel won't work here, they don't keep a process alive between requests.

1. Push this repo to GitHub.
2. Railway: New Project → Deploy from GitHub repo (auto-detects `pom.xml`).
   Render: New → Web Service → build command `mvn clean package -DskipTests`,
   start command `java -jar target/quiz-socket-0.1.0.jar`.
3. Before deploying, change `application.yml` to read the platform's port:
```yaml
   server:
     port: ${PORT:8080}
```
   Railway/Render inject `PORT` at runtime; this falls back to `8080` locally.

- Production URL: **(add your deployment link here)**

---

## 📋 Scope — what this isn't

Portfolio piece, not a production service:
- No session-to-player binding on WebSocket messages (payload trusts the
  claimed `playerId` rather than verifying it against the sending session)
- No reconnect handling if a player's connection drops mid-game
- No host migration if the host disconnects
- No persistence — restarting the server wipes every room
- No auth beyond the room code
- Single-instance only — state is a `ConcurrentHashMap` on one JVM

---

## 📜 License
MIT

