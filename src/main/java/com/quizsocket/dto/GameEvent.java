package com.quizsocket.dto;

import java.util.List;
import java.util.Map;

/**
 * Single envelope type for every server -> client broadcast so the frontend
 * has one message handler with a switch on `type`.
 */
public record GameEvent(String type, Object payload) {

    public static GameEvent playerJoined(String playerName, List<String> allPlayers) {
        return new GameEvent("PLAYER_JOINED", Map.of("playerName", playerName, "players", allPlayers));
    }

    public static GameEvent gameStarted() {
        return new GameEvent("GAME_STARTED", Map.of());
    }

    public static GameEvent question(Object publicQuestionView) {
        return new GameEvent("QUESTION", publicQuestionView);
    }

    public static GameEvent answerResult(String playerId, boolean correct, int pointsAwarded, int newScore) {
        return new GameEvent("ANSWER_RESULT", Map.of(
                "playerId", playerId,
                "correct", correct,
                "pointsAwarded", pointsAwarded,
                "newScore", newScore
        ));
    }

    public static GameEvent leaderboard(List<Map<String, Object>> standings) {
        return new GameEvent("LEADERBOARD", standings);
    }

    public static GameEvent questionEnded(int correctIndex) {
        return new GameEvent("QUESTION_ENDED", Map.of("correctIndex", correctIndex));
    }

    public static GameEvent gameFinished(List<Map<String, Object>> finalStandings) {
        return new GameEvent("GAME_FINISHED", finalStandings);
    }

    public static GameEvent error(String message) {
        return new GameEvent("ERROR", Map.of("message", message));
    }
}
