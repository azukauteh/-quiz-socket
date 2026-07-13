# 🎮 Quiz Socket

A **real-time multiplayer quiz game** built with **Spring Boot 3.2**, **Java 17**, and **WebSockets (STOMP)**.

Players can create private game rooms, invite others using a unique room code, answer timed trivia questions, and compete in real time. The backend is designed with thread-safe game logic to ensure fair scoring even under concurrent submissions.

---

## 📸 Demo

### Gameplay

<p align="center">
  <img src="https://i.imgur.com/bl0SvB8.jpeg" alt="Quiz Socket Gameplay" width="45%">
  <img src="https://i.imgur.com/LPDCwlk.jpeg" alt="Quiz Socket Room" width="45%">
</p>

**Live Demo:** https://quizsocket-i3jxadh1.b4a.run

---

# ✨ Features

- ⚡ Real-time multiplayer gameplay using **STOMP over WebSockets**
- 🏠 Create private quiz rooms with unique **6-character room codes**
- 👥 Join existing rooms instantly
- ⏱️ Timed quiz rounds with automatic progression
- ✅ Server-authoritative scoring (clients never determine correctness)
- 🔒 Thread-safe answer processing using concurrent collections
- 🧪 Concurrency tested against simultaneous duplicate answer submissions
- 🎲 Randomized question order from an extensible question bank
- 📱 Lightweight browser-based frontend

---

# 🛠 Tech Stack

## 🛠 Tech Stack
| Category | Technology |
|----------|------------|
| Language | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Messaging | STOMP over WebSocket |
| WebSocket Fallback | SockJS |
| Validation | Jakarta Bean Validation (`spring-boot-starter-validation`) |
| Build Tool | Maven |
| Testing | JUnit 5, Mockito |
| Logging | SLF4J + Logback |
| Frontend | Vanilla JS, HTML, CSS (SockJS/stomp.js via CDN) |
| Containerization | Docker (multi-stage build) |

---

# 📁 Project Structure

```text
src/
├── main/
│   ├── java/com/quizsocket/
│   │   ├── QuizSocketApplication.java
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── model/
│   │   └── service/
│   │
│   └── resources/
│       ├── application.yml
│       └── static/
│           └── index.html
│
└── test/
    └── java/com/quizsocket/service/
        ├── RoomServiceTest.java
        └── GameEngineTest.java
```

---

# 🚀 Getting Started

## Prerequisites

- Java 17 or later
- Maven 3.8+

---

## Installation

Clone the repository:

```bash
git clone https://github.com/azukauteh/quiz-socket.git

cd quiz-socket
```

Run the application:

```bash
mvn clean spring-boot:run
```

The application will start on:

```
http://localhost:8080
```

---

# 🎮 Playing the Game

1. Open the application in two browser windows.
2. Create a room in the first window.
3. Copy the generated room code.
4. Join the room from the second window.
5. The host starts the game.
6. Players answer questions before the timer expires.
7. Scores update instantly for everyone.

---

# 🧪 Running Tests

Execute all tests:

```bash
mvn test
```

Current test coverage includes:

- Room creation
- Room code generation
- Join validation
- Duplicate player handling
- Game state transitions
- Answer validation
- Server-side scoring
- Concurrency protection
- Timing behavior

One concurrency test verifies that **8 simultaneous duplicate answer submissions** are processed safely and score **only once**.

---

# ⚠️ Current Limitations

This project was built as a **portfolio demonstration**, not a production-ready service.

Current limitations include:

- No authentication
- Room code is the only access control
- No reconnect support after disconnects
- No spectator mode
- No host migration
- No persistent storage (all data is stored in memory)
- Single-server deployment only
- WebSocket messages trust the supplied player ID (no session binding)

---

# 🏗 Architecture

```text
Browser
    │
    ▼
Spring Boot
    │
    ├── REST API
    │     ├── Create Room
    │     ├── Join Room
    │     └── Start Game
    │
    └── STOMP WebSocket
          ├── Questions
          ├── Answers
          ├── Score Updates
          └── Game Events

                │
                ▼

         Concurrent Game Engine
                │
                ▼

        In-Memory Room Storage
```

---

# 📌 Future Improvements

- User authentication
- Persistent database storage
- Spectator mode
- Player reconnect support
- Host migration
- Multiple game categories
- Horizontal scaling with Redis pub/sub

---

# 🌐 Deployment

The application is deployed and publicly accessible at:

**https://quizsocket-i3jxadh1.b4a.run**

---

# 📄 License

This project is licensed under the **MIT License**.

---

## 👨‍💻 Author

Built by **Azuka Uteh**

Backend Software Engineer 
