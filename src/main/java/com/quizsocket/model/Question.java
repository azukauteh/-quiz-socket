package com.quizsocket.model;

import java.util.List;

/**
 * A single trivia question. correctIndex is never sent to clients while a
 * question is active (see QuestionPublicView).
 */
public record Question(
        String id,
        String text,
        List<String> options,
        int correctIndex,
        int timeLimitSeconds
) {
    public QuestionPublicView toPublicView(int questionNumber, int totalQuestions) {
        return new QuestionPublicView(id, text, options, timeLimitSeconds, questionNumber, totalQuestions);
    }

    public record QuestionPublicView(
            String id,
            String text,
            List<String> options,
            int timeLimitSeconds,
            int questionNumber,
            int totalQuestions
    ) {}
}
