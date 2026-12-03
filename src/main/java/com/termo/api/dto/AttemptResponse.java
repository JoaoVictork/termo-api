package com.termo.api.dto;

import com.termo.api.domain.LetterFeedback;

import java.util.List;

public record AttemptResponse(
        int attemptNumber,
        String word,
        List<LetterFeedback> feedback
) {
}

