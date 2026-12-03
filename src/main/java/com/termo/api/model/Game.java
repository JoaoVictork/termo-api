package com.termo.api.model;

import com.termo.api.domain.GameStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "games")
public class Game {

    public static final int DEFAULT_WORD_LENGTH = 5;
    public static final int DEFAULT_MAX_ATTEMPTS = 6;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "target_word_id", nullable = false)
    private Word targetWord;

    @Column(name = "word_length", nullable = false)
    private int wordLength;

    @Column(name = "max_attempts", nullable = false)
    private int maxAttempts;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GameStatus status;

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("attemptNumber ASC")
    private List<Guess> guesses = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    protected Game() {
    }

    public Game(Word targetWord, int maxAttempts) {
        this.targetWord = targetWord;
        this.wordLength = targetWord.getWordLength();
        this.maxAttempts = maxAttempts;
        this.status = GameStatus.IN_PROGRESS;
        this.createdAt = LocalDateTime.now();
    }

    public Guess addGuess(String displayWord, String normalizedWord, String feedbackCodes, boolean won) {
        int nextAttempt = this.guesses.size() + 1;
        Guess guess = new Guess(this, nextAttempt, displayWord, normalizedWord, feedbackCodes);
        this.guesses.add(guess);

        if (won) {
            this.status = GameStatus.WON;
            this.finishedAt = LocalDateTime.now();
        } else if (this.guesses.size() >= this.maxAttempts) {
            this.status = GameStatus.LOST;
            this.finishedAt = LocalDateTime.now();
        }
        return guess;
    }

    public boolean isFinished() {
        return this.status != GameStatus.IN_PROGRESS;
    }

    public int getRemainingAttempts() {
        return Math.max(0, this.maxAttempts - this.guesses.size());
    }

    public UUID getId() {
        return id;
    }

    public Word getTargetWord() {
        return targetWord;
    }

    public int getWordLength() {
        return wordLength;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public GameStatus getStatus() {
        return status;
    }

    public List<Guess> getGuesses() {
        return Collections.unmodifiableList(guesses);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }
}

