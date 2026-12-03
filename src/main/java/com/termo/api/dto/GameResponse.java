package com.termo.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.termo.api.domain.GameStatus;

import java.util.List;
import java.util.UUID;

public record GameResponse(
        UUID gameId,
        GameStatus status,
        int wordLength,
        int maxAttempts,
        int attemptsUsed,
        int remainingAttempts,
        List<AttemptResponse> attempts,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        String secretWord
) {
}

