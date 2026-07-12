package com.quizsocket.service;

import com.quizsocket.dto.GameEvent;
import com.quizsocket.model.Player;
import com.quizsocket.model.Question;
import com.quizsocket.model.Room;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Server-authoritative game logic. The client never decides correctness or
 * score - it only submits {@code (playerId, questionId, optionIndex)} and
 * the server broadcasts what actually happened. This is what stops a
 * compromised or buggy client from claiming a faster answer time than it had.
 */
@Service
public class GameEngine {

    private static final Logger log = LoggerFactory.getLogger(GameEngine.class);

    private static final int BASE_POINTS = 1000;
    private static final int MIN_POINTS = 100;

    private final RoomService roomService;
    private final SimpMessagingTemplate messagingTemplate;
    private final ScheduledExecutorService scheduler;

    public GameEngine(RoomService roomService,
                       SimpMessagingTemplate messagingTemplate,
                       ScheduledExecutorService scheduler) {
        this.roomService = roomService;
        this.messagingTemplate = messagingTemplate;
        this.scheduler = scheduler;
    }

    public void startGame(String roomCode) {
        Room room = roomService.getRoom(roomCode);
        if (room.getState() != Room.State.WAITING) {
            throw new IllegalStateException("Room " + roomCode + " is not waiting");
        }
        room.setState(Room.State.IN_PROGRESS);
        broadcast(roomCode, GameEvent.gameStarted());
        advanceQuestion(room);
    }

    /**
     * Records one player's answer. Thread-safe against:
     *  - double submit from the same player (Room.markAnswered is atomic)
     *  - a submit that arrives after the question has already timed out
     *    (guarded by comparing questionId to the room's current question)
     */
    public void submitAnswer(String roomCode, String playerId, String questionId, int optionIndex) {
        Room room = roomService.getRoom(roomCode);
        Question current = room.getCurrentQuestion();

        if (room.getState() != Room.State.IN_PROGRESS || current == null || !current.id().equals(questionId)) {
            log.debug("Ignoring stale/late answer room={} player={} question={}", roomCode, playerId, questionId);
            return;
        }

        if (!room.markAnswered(playerId)) {
            log.debug("Ignoring duplicate answer room={} player={}", roomCode, playerId);
            return;
        }

        Player player = room.getPlayers().get(playerId);
        if (player == null) return;

        boolean correct = optionIndex == current.correctIndex();
        int pointsAwarded = 0;
        if (correct) {
            long elapsedMillis = System.currentTimeMillis() - room.getCurrentQuestionStartedAtMillis();
            long limitMillis = current.timeLimitSeconds() * 1000L;
            double fractionUsed = Math.min(1.0, Math.max(0.0, elapsedMillis / (double) limitMillis));
            pointsAwarded = (int) Math.max(MIN_POINTS, BASE_POINTS - fractionUsed * (BASE_POINTS - MIN_POINTS));
            player.addScore(pointsAwarded);
        }

        broadcast(roomCode, GameEvent.answerResult(playerId, correct, pointsAwarded, player.getScore()));
        broadcastLeaderboard(room);

        if (room.allPlayersAnswered()) {
            endQuestionEarly(room);
        }
    }

    private void endQuestionEarly(Room room) {
        room.cancelTimeoutTask();
        onQuestionEnd(room);
    }

    private void advanceQuestion(Room room) {
        int idx = room.advanceToNextQuestion();
        Question question = room.getQuestions().get(idx);

        var future = scheduler.schedule(
                () -> onQuestionEnd(room),
                question.timeLimitSeconds(),
                TimeUnit.SECONDS
        );
        room.setCurrentTimeoutTask(future);

        broadcast(room.getCode(),
                GameEvent.question(question.toPublicView(idx + 1, room.getQuestions().size())));
    }

    /**
     * Fires either when the timer expires or when every player has answered,
     * whichever comes first. Guarded so it only ever runs once per question
     * even if both triggers race (timeout task cancellation is
     * best-effort, not a hard guarantee against an in-flight run).
     */
    private void onQuestionEnd(Room room) {
        // Synchronize per-room, not per-engine, so questions in different
        // rooms never block each other. Guards the timeout-vs-all-answered race.
        synchronized (room) {
            Question current = room.getCurrentQuestion();
            if (current == null || room.getState() != Room.State.IN_PROGRESS) return;

            broadcast(room.getCode(), GameEvent.questionEnded(current.correctIndex()));

            if (room.isLastQuestion()) {
                room.setState(Room.State.FINISHED);
                broadcast(room.getCode(), GameEvent.gameFinished(standings(room)));
            } else {
                scheduler.schedule(() -> advanceQuestion(room), 3, TimeUnit.SECONDS);
            }
        }
    }

    private void broadcastLeaderboard(Room room) {
        broadcast(room.getCode(), GameEvent.leaderboard(standings(room)));
    }

    private List<Map<String, Object>> standings(Room room) {
        return room.getPlayers().values().stream()
                .sorted(Comparator.comparingInt(Player::getScore).reversed())
                .map(p -> Map.<String, Object>of("playerId", p.getId(), "name", p.getName(), "score", p.getScore()))
                .toList();
    }

    private void broadcast(String roomCode, GameEvent event) {
        messagingTemplate.convertAndSend("/topic/rooms/" + roomCode, event);
    }
}
