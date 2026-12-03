package com.termo.api.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Motor puro de avaliação do Termo (sem dependência de framework ou banco).
 * Implementa a regra oficial em duas passadas para lidar corretamente com letras repetidas.
 */
public final class TermoEvaluator {

    private TermoEvaluator() {
    }

    public static List<LetterFeedback> evaluate(String targetNormalized, String guessNormalized, String guessDisplay) {
        if (targetNormalized == null || guessNormalized == null || guessDisplay == null) {
            throw new IllegalArgumentException("Palavras não podem ser nulas.");
        }
        int length = targetNormalized.length();
        if (guessNormalized.length() != length || guessDisplay.length() != length) {
            throw new IllegalArgumentException("Palavra alvo e palpite devem ter o mesmo tamanho.");
        }

        LetterStatus[] statuses = new LetterStatus[length];
        int[] remainingCounts = new int[26];

        // 1ª passada: marca letras na posição exata (CORRECT) e conta sobras da palavra-alvo
        for (int i = 0; i < length; i++) {
            char targetChar = targetNormalized.charAt(i);
            char guessChar = guessNormalized.charAt(i);
            if (guessChar == targetChar) {
                statuses[i] = LetterStatus.CORRECT;
            } else {
                remainingCounts[targetChar - 'A']++;
            }
        }

        // 2ª passada: marca letras existentes fora de posição (PRESENT) respeitando a contagem restante
        for (int i = 0; i < length; i++) {
            if (statuses[i] == LetterStatus.CORRECT) {
                continue;
            }
            char guessChar = guessNormalized.charAt(i);
            int idx = guessChar - 'A';
            if (remainingCounts[idx] > 0) {
                statuses[i] = LetterStatus.PRESENT;
                remainingCounts[idx]--;
            } else {
                statuses[i] = LetterStatus.ABSENT;
            }
        }

        List<LetterFeedback> feedback = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            feedback.add(new LetterFeedback(guessDisplay.charAt(i), statuses[i]));
        }
        return feedback;
    }

    public static boolean isWinningFeedback(List<LetterFeedback> feedback) {
        return !feedback.isEmpty() && feedback.stream().allMatch(f -> f.status() == LetterStatus.CORRECT);
    }

    public static String encodeStatuses(List<LetterFeedback> feedback) {
        StringBuilder sb = new StringBuilder(feedback.size());
        for (LetterFeedback item : feedback) {
            sb.append(switch (item.status()) {
                case CORRECT -> 'C';
                case PRESENT -> 'P';
                case ABSENT -> 'A';
            });
        }
        return sb.toString();
    }

    public static List<LetterFeedback> decodeFeedback(String displayWord, String encodedStatuses) {
        if (displayWord.length() != encodedStatuses.length()) {
            throw new IllegalStateException("Feedback salvo inconsistente com a palavra.");
        }
        List<LetterFeedback> result = new ArrayList<>(displayWord.length());
        for (int i = 0; i < displayWord.length(); i++) {
            LetterStatus status = switch (encodedStatuses.charAt(i)) {
                case 'C' -> LetterStatus.CORRECT;
                case 'P' -> LetterStatus.PRESENT;
                case 'A' -> LetterStatus.ABSENT;
                default -> throw new IllegalStateException("Código de status inválido: " + encodedStatuses.charAt(i));
            };
            result.add(new LetterFeedback(displayWord.charAt(i), status));
        }
        return result;
    }
}

