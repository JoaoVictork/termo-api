package com.termo.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "words")
public class Word {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "display_word", nullable = false, length = 20)
    private String displayWord;

    @Column(name = "normalized_word", nullable = false, unique = true, length = 20)
    private String normalizedWord;

    @Column(name = "word_length", nullable = false)
    private int wordLength;

    @Column(nullable = false)
    private boolean playable = true;

    protected Word() {
    }

    public Word(String displayWord, String normalizedWord, boolean playable) {
        this.displayWord = displayWord;
        this.normalizedWord = normalizedWord;
        this.wordLength = normalizedWord.length();
        this.playable = playable;
    }

    public Long getId() {
        return id;
    }

    public String getDisplayWord() {
        return displayWord;
    }

    public String getNormalizedWord() {
        return normalizedWord;
    }

    public int getWordLength() {
        return wordLength;
    }

    public boolean isPlayable() {
        return playable;
    }
}

