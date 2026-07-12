package com.quizsocket.model;


import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * All state for a single game room. Every mutable field is a concurrent
 * structure or atomic because multiple players' WebSocket sessions (each on
 * their own thread) read/write this concurrently.
 */
public class Room {

    public enum State { WAITING, IN_PROGRESS, FINISHED }

    private final String code;
    private final String hostPlayerId;
    private final List<Question> questions;
    private final Map<String, Player> players = new ConcurrentHashMap<>();

    private volatile State state = State.WAITING;
    private final AtomicInteger currentQuestionIndex = new AtomicInteger(-1);
    private volatile long currentQuestionStartedAtMillis = 0L;

    // playerId -> true, marks "already answered current question".
    // ConcurrentHashMap.putIfAbsent is the atomic guard against double-submit.
    private final Map<String, Boolean> answeredThisQuestion = new ConcurrentHashMap<>();

    private volatile ScheduledFuture<?> currentTimeoutTask;

    public Room(String code, String hostPlayerId, List<Question> questions) {
        this.code = code;
        this.hostPlayerId = hostPlayerId;
        this.questions = questions;
    }

    public String getCode() { return code; }
    public String getHostPlayerId() { return hostPlayerId; }
    public List<Question> getQuestions() { return questions; }
    public Map<String, Player> getPlayers() { return players; }
    public State getState() { return state; }
    public void setState(State state) { this.state = state; }

    public int getCurrentQuestionIndex() { return currentQuestionIndex.get(); }
    public int advanceToNextQuestion() {
        answeredThisQuestion.clear();
        int idx = currentQuestionIndex.incrementAndGet();
        currentQuestionStartedAtMillis = System.currentTimeMillis();
        return idx;
    }

    public Question getCurrentQuestion() {
        int idx = currentQuestionIndex.get();
        if (idx < 0 || idx >= questions.size()) return null;
        return questions.get(idx);
    }

    public boolean isLastQuestion() {
        return currentQuestionIndex.get() >= questions.size() - 1;
    }

    public long getCurrentQuestionStartedAtMillis() { return currentQuestionStartedAtMillis; }

    /**
     * Atomically marks a player as having answered. Returns true only for the
     * FIRST call for a given player on the current question, so a double
     * submit (double click, retry, duplicate WebSocket frame) never scores
     * twice.
     */
    public boolean markAnswered(String playerId) {
        return answeredThisQuestion.putIfAbsent(playerId, Boolean.TRUE) == null;
    }

    public boolean allPlayersAnswered() {
        return answeredThisQuestion.size() >= players.size() && !players.isEmpty();
    }

    public void setCurrentTimeoutTask(ScheduledFuture<?> task) {
        if (this.currentTimeoutTask != null) {
            this.currentTimeoutTask.cancel(false);
        }
        this.currentTimeoutTask = task;
    }

    public void cancelTimeoutTask() {
        if (this.currentTimeoutTask != null) {
            this.currentTimeoutTask.cancel(false);
        }
    }
}
