package com.termo.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "guesses")
public class Guess {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @Column(name = "attempt_number", nullable = false)
    private int attemptNumber;

    @Column(name = "display_word", nullable = false, length = 20)
    private String displayWord;

    @Column(name = "normalized_word", nullable = false, length = 20)
    private String normalizedWord;

    @Column(name = "feedback_codes", nullable = false, length = 20)
    private String feedbackCodes;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected Guess() {
    }

    public Guess(Game game, int attemptNumber, String displayWord, String normalizedWord, String feedbackCodes) {
        this.game = game;
        this.attemptNumber = attemptNumber;
        this.displayWord = displayWord;
        this.normalizedWord = normalizedWord;
        this.feedbackCodes = feedbackCodes;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Game getGame() {
        return game;
    }

    public int getAttemptNumber() {
        return attemptNumber;
    }

    public String getDisplayWord() {
        return displayWord;
    }

    public String getNormalizedWord() {
        return normalizedWord;
    }

    public String getFeedbackCodes() {
        return feedbackCodes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

