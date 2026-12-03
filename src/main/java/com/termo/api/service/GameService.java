package com.termo.api.service;

import com.termo.api.domain.LetterFeedback;
import com.termo.api.domain.TermoEvaluator;
import com.termo.api.domain.TextNormalizer;
import com.termo.api.dto.AttemptResponse;
import com.termo.api.dto.GameResponse;
import com.termo.api.exception.GameAlreadyFinishedException;
import com.termo.api.exception.GameNotFoundException;
import com.termo.api.exception.InvalidGuessException;
import com.termo.api.model.Game;
import com.termo.api.model.Guess;
import com.termo.api.model.Word;
import com.termo.api.repository.GameRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class GameService {

    private final GameRepository gameRepository;
    private final WordProvider wordProvider;

    public GameService(GameRepository gameRepository, WordProvider wordProvider) {
        this.gameRepository = gameRepository;
        this.wordProvider = wordProvider;
    }

    @Transactional
    public GameResponse startNewGame() {
        Word targetWord = wordProvider.pickRandomPlayableWord(Game.DEFAULT_WORD_LENGTH);
        Game game = new Game(targetWord, Game.DEFAULT_MAX_ATTEMPTS);
        Game saved = gameRepository.save(game);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public GameResponse getGame(UUID gameId) {
        Game game = findGameOrThrow(gameId);
        return toResponse(game);
    }

    @Transactional
    public GameResponse submitGuess(UUID gameId, String rawWord) {
        Game game = findGameOrThrow(gameId);

        if (game.isFinished()) {
            throw new GameAlreadyFinishedException(gameId);
        }

        String normalizedGuess = TextNormalizer.normalize(rawWord);
        if (normalizedGuess.length() != game.getWordLength()) {
            throw new InvalidGuessException(
                    "O palpite deve conter exatamente " + game.getWordLength() + " letras.");
        }
        if (!TextNormalizer.isOnlyLetters(normalizedGuess)) {
            throw new InvalidGuessException("O palpite deve conter apenas letras.");
        }

        Word dictionaryWord = wordProvider.findValidWord(normalizedGuess)
                .orElseThrow(() -> new InvalidGuessException("Palavra não encontrada no dicionário."));

        List<LetterFeedback> feedback = TermoEvaluator.evaluate(
                game.getTargetWord().getNormalizedWord(),
                dictionaryWord.getNormalizedWord(),
                dictionaryWord.getDisplayWord()
        );
        boolean won = TermoEvaluator.isWinningFeedback(feedback);
        String encodedStatuses = TermoEvaluator.encodeStatuses(feedback);

        game.addGuess(
                dictionaryWord.getDisplayWord(),
                dictionaryWord.getNormalizedWord(),
                encodedStatuses,
                won
        );

        Game saved = gameRepository.save(game);
        return toResponse(saved);
    }

    private Game findGameOrThrow(UUID gameId) {
        return gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId));
    }

    private GameResponse toResponse(Game game) {
        List<AttemptResponse> attempts = game.getGuesses().stream()
                .map(this::toAttemptResponse)
                .toList();

        String revealedSecret = game.isFinished() ? game.getTargetWord().getDisplayWord() : null;

        return new GameResponse(
                game.getId(),
                game.getStatus(),
                game.getWordLength(),
                game.getMaxAttempts(),
                attempts.size(),
                game.getRemainingAttempts(),
                attempts,
                revealedSecret
        );
    }

    private AttemptResponse toAttemptResponse(Guess guess) {
        List<LetterFeedback> feedback = TermoEvaluator.decodeFeedback(
                guess.getDisplayWord(),
                guess.getFeedbackCodes()
        );
        return new AttemptResponse(guess.getAttemptNumber(), guess.getDisplayWord(), feedback);
    }
}

