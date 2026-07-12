package com.quizsocket.controller;

import com.quizsocket.dto.AnswerSubmission;
import com.quizsocket.dto.GameEvent;
import com.quizsocket.service.GameEngine;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class GameWebSocketController {

    private static final Logger log = LoggerFactory.getLogger(GameWebSocketController.class);

    private final GameEngine gameEngine;
    private final SimpMessagingTemplate messagingTemplate;

    public GameWebSocketController(GameEngine gameEngine, SimpMessagingTemplate messagingTemplate) {
        this.gameEngine = gameEngine;
        this.messagingTemplate = messagingTemplate;
    }

    /** Client sends to /app/rooms/{code}/start (host only, enforced client-side + here). */
    @MessageMapping("/rooms/{code}/start")
    public void start(@DestinationVariable String code) {
        try {
            gameEngine.startGame(code);
        } catch (Exception ex) {
            log.warn("start failed room={} reason={}", code, ex.getMessage());
            messagingTemplate.convertAndSend("/topic/rooms/" + code, GameEvent.error(ex.getMessage()));
        }
    }

    /** Client sends to /app/rooms/{code}/answer with an AnswerSubmission payload. */
    @MessageMapping("/rooms/{code}/answer")
    public void answer(@DestinationVariable String code, @Valid @Payload AnswerSubmission submission) {
        try {
            gameEngine.submitAnswer(code, submission.playerId(), submission.questionId(), submission.optionIndex());
        } catch (Exception ex) {
            log.warn("answer failed room={} player={} reason={}", code, submission.playerId(), ex.getMessage());
        }
    }
}
