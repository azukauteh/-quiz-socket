package com.quizsocket.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AnswerSubmission(
        @NotBlank String playerId,
        @NotBlank String questionId,
        @NotNull Integer optionIndex
) {}
