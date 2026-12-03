package com.termo.api.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static com.termo.api.domain.LetterStatus.ABSENT;
import static com.termo.api.domain.LetterStatus.CORRECT;
import static com.termo.api.domain.LetterStatus.PRESENT;
import static org.assertj.core.api.Assertions.assertThat;

class TermoEvaluatorTest {

    @Test
    void shouldMarkAllCorrectOnExactMatch() {
        List<LetterFeedback> feedback = TermoEvaluator.evaluate("TERMO", "TERMO", "TERMO");

        assertThat(TermoEvaluator.isWinningFeedback(feedback)).isTrue();
        assertThat(feedback).extracting(LetterFeedback::status)
                .containsExactly(CORRECT, CORRECT, CORRECT, CORRECT, CORRECT);
    }

    @Test
    void shouldHandleDuplicateLettersWhenLaterLetterIsExactMatch() {
        // Alvo: NOITE (um T na pos 3, um E na pos 4)
        // Palpite: TESTE (T nas pos 0 e 3; E nas pos 1 e 4)
        // Como pos 3 e 4 são exatas, o primeiro T e o primeiro E devem ser ABSENT.
        List<LetterFeedback> feedback = TermoEvaluator.evaluate("NOITE", "TESTE", "TESTE");

        assertThat(TermoEvaluator.isWinningFeedback(feedback)).isFalse();
        assertThat(feedback).extracting(LetterFeedback::status)
                .containsExactly(ABSENT, ABSENT, ABSENT, CORRECT, CORRECT);
    }

    @Test
    void shouldLimitPresentCountToRemainingTargetLetters() {
        // Alvo: CASAL (dois As nas pos 1 e 3)
        // Palpite: ARARA (três As nas pos 0, 2 e 4; nenhum na posição exata)
        // Apenas os dois primeiros As podem ser PRESENT; o terceiro deve ser ABSENT.
        List<LetterFeedback> feedback = TermoEvaluator.evaluate("CASAL", "ARARA", "ARARA");

        assertThat(feedback).extracting(LetterFeedback::status)
                .containsExactly(PRESENT, ABSENT, PRESENT, ABSENT, ABSENT);
    }

    @Test
    void shouldNormalizeAccentsAndCedilhaWhilePreservingDisplayLetters() {
        String normalizedTarget = TextNormalizer.normalize("Órgão");
        String normalizedGuess = TextNormalizer.normalize("orgao");
        String displayGuess = TextNormalizer.toDisplay("órgão");

        assertThat(normalizedTarget).isEqualTo("ORGAO");
        assertThat(TextNormalizer.normalize("Açude")).isEqualTo("ACUDE");

        List<LetterFeedback> feedback = TermoEvaluator.evaluate(normalizedTarget, normalizedGuess, displayGuess);
        assertThat(TermoEvaluator.isWinningFeedback(feedback)).isTrue();
        assertThat(feedback).extracting(LetterFeedback::letter)
                .containsExactly('Ó', 'R', 'G', 'Ã', 'O');
    }

    @Test
    void shouldEncodeAndDecodeStatusesRoundTrip() {
        List<LetterFeedback> original = TermoEvaluator.evaluate("CASAL", "ARARA", "ARARA");
        String encoded = TermoEvaluator.encodeStatuses(original);
        List<LetterFeedback> decoded = TermoEvaluator.decodeFeedback("ARARA", encoded);

        assertThat(encoded).isEqualTo("PAPAA");
        assertThat(decoded).isEqualTo(original);
    }
}

