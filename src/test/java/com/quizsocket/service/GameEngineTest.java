package com.quizsocket.service;

import com.quizsocket.dto.GameEvent;
import com.quizsocket.model.Player;
import com.quizsocket.model.Question;
import com.quizsocket.model.Room;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class GameEngineTest {

    private static final int BASE_POINTS = 1000;
    private static final int MIN_POINTS = 100;

    private RoomService roomService;
    private SimpMessagingTemplate messagingTemplate;
    private ScheduledExecutorService scheduler;
    private GameEngine gameEngine;

    @BeforeEach
    void setUp() {
        roomService = new RoomService(new QuestionBank());
        messagingTemplate = mock(SimpMessagingTemplate.class);
        // Real scheduler, not a mock - the timeout race is exactly what these
        // tests are guarding, and a mocked scheduler would never actually race.
        scheduler = Executors.newScheduledThreadPool(4);
        gameEngine = new GameEngine(roomService, messagingTemplate, scheduler);
    }

    @AfterEach
    void tearDown() {
        scheduler.shutdownNow();
    }

    // --- helpers -------------------------------------------------------

    /** Creates a room with the given number of players and starts the game. */
    private Room createStartedRoom(int totalPlayers) {
        Room room = roomService.createRoom("Host");
        for (int i = 1; i < totalPlayers; i++) {
            roomService.joinRoom(room.getCode(), "Player" + i);
        }
        gameEngine.startGame(room.getCode());
        return room;
    }

    private List<GameEvent> capturedEvents() {
        ArgumentCaptor<GameEvent> captor = ArgumentCaptor.forClass(GameEvent.class);
        verify(messagingTemplate, atLeast(0)).convertAndSend(anyString(), captor.capture());
        return captor.getAllValues();
    }

    private long countEventsOfType(String type) {
        return capturedEvents().stream().filter(e -> e.type().equals(type)).count();
    }

    // --- startGame -------------------------------------------------------

    @Test
    void startGame_movesRoomToInProgressAndBroadcastsFirstQuestion() {
        Room room = createStartedRoom(1);

        assertEquals(Room.State.IN_PROGRESS, room.getState());
        assertNotNull(room.getCurrentQuestion());
        assertEquals(1L, countEventsOfType("QUESTION"), "exactly one QUESTION event expected after start");
    }

    @Test
    void startGame_rejectedIfRoomAlreadyInProgress() {
        Room room = createStartedRoom(1);

        assertThrows(IllegalStateException.class, () -> gameEngine.startGame(room.getCode()));
    }

    // --- scoring -------------------------------------------------------

    @Test
    void submitAnswer_correctAnswerAwardsPointsWithinExpectedRange() {
        Room room = createStartedRoom(1);
        String hostId = room.getHostPlayerId();
        Question q = room.getCurrentQuestion();

        gameEngine.submitAnswer(room.getCode(), hostId, q.id(), q.correctIndex());

        int score = room.getPlayers().get(hostId).getScore();
        assertTrue(score >= MIN_POINTS && score <= BASE_POINTS,
                "score " + score + " should be between " + MIN_POINTS + " and " + BASE_POINTS);
    }

    @Test
    void submitAnswer_wrongAnswerAwardsNoPoints() {
        Room room = createStartedRoom(1);
        String hostId = room.getHostPlayerId();
        Question q = room.getCurrentQuestion();
        int wrongIndex = (q.correctIndex() + 1) % q.options().size();

        gameEngine.submitAnswer(room.getCode(), hostId, q.id(), wrongIndex);

        assertEquals(0, room.getPlayers().get(hostId).getScore());
    }

    // --- double-submit guard (the race condition that actually matters) --

    @Test
    void submitAnswer_concurrentDuplicateSubmissionFromSamePlayerScoresOnlyOnce() throws InterruptedException {
        Room room = createStartedRoom(1);
        String hostId = room.getHostPlayerId();
        Question q = room.getCurrentQuestion();

        int threadCount = 8;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        ExecutorService racers = Executors.newFixedThreadPool(threadCount);

        for (int i = 0; i < threadCount; i++) {
            racers.submit(() -> {
                try {
                    startLatch.await();
                    gameEngine.submitAnswer(room.getCode(), hostId, q.id(), q.correctIndex());
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown(); // release all 8 threads at once to maximize the race window
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "racer threads did not finish in time");
        racers.shutdown();

        int score = room.getPlayers().get(hostId).getScore();
        assertTrue(score >= MIN_POINTS && score <= BASE_POINTS,
                "8 concurrent identical submissions must score exactly once, got score=" + score);

        long correctResultBroadcasts = capturedEvents().stream()
                .filter(e -> e.type().equals("ANSWER_RESULT"))
                .filter(e -> Boolean.TRUE.equals(((Map<?, ?>) e.payload()).get("correct")))
                .count();
        assertEquals(1, correctResultBroadcasts,
                "expected exactly one ANSWER_RESULT broadcast despite " + threadCount + " concurrent submissions");
    }

    // --- stale / late answers -------------------------------------------

    @Test
    void submitAnswer_ignoredWhenQuestionIdDoesNotMatchCurrentQuestion() {
        Room room = createStartedRoom(1);
        String hostId = room.getHostPlayerId();

        gameEngine.submitAnswer(room.getCode(), hostId, "not-the-real-question-id", 0);

        assertEquals(0, room.getPlayers().get(hostId).getScore());
        assertEquals(0L, countEventsOfType("ANSWER_RESULT"),
                "a stale/mismatched questionId must never produce a scored result");
    }

    @Test
    void submitAnswer_ignoredWhenRoomHasNotStartedYet() {
        Room room = roomService.createRoom("Host"); // not started
        String hostId = room.getHostPlayerId();

        // No current question exists yet, so any questionId is "wrong" by definition.
        gameEngine.submitAnswer(room.getCode(), hostId, "q1", 0);

        assertEquals(0, room.getPlayers().get(hostId).getScore());
        verifyNoInteractions(messagingTemplate);
    }

    @Test
    void submitAnswer_ignoredForUnknownPlayerId() {
        Room room = createStartedRoom(1);
        Question q = room.getCurrentQuestion();

        // Must not throw for a playerId that isn't in the room.
        assertDoesNotThrow(() ->
                gameEngine.submitAnswer(room.getCode(), "ghost-player-id", q.id(), q.correctIndex()));
    }

    // --- question ends early once everyone has answered ------------------

    @Test
    void submitAnswer_allPlayersAnsweredEndsQuestionImmediatelyWithoutWaitingForTimeout() {
        Room room = createStartedRoom(2);
        Question q = room.getCurrentQuestion();
        List<String> playerIds = room.getPlayers().keySet().stream().toList();

        assertEquals(0L, countEventsOfType("QUESTION_ENDED"));

        gameEngine.submitAnswer(room.getCode(), playerIds.get(0), q.id(), q.correctIndex());
        assertEquals(0L, countEventsOfType("QUESTION_ENDED"), "should not end after only 1 of 2 players answered");

        gameEngine.submitAnswer(room.getCode(), playerIds.get(1), q.id(), q.correctIndex());

        assertEquals(1L, countEventsOfType("QUESTION_ENDED"),
                "question should end synchronously the moment the last player answers, not wait for the timeout");
    }
}
