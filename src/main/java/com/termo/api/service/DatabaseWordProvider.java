package com.termo.api.service;

import com.termo.api.model.Word;
import com.termo.api.repository.WordRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class DatabaseWordProvider implements WordProvider {

    private final WordRepository wordRepository;

    public DatabaseWordProvider(WordRepository wordRepository) {
        this.wordRepository = wordRepository;
    }

    @Override
    public Word pickRandomPlayableWord(int wordLength) {
        List<Word> words = wordRepository.findByWordLengthAndPlayableTrue(wordLength);
        if (words.isEmpty()) {
            throw new IllegalStateException("Nenhuma palavra jogável encontrada com tamanho " + wordLength);
        }
        int randomIndex = ThreadLocalRandom.current().nextInt(words.size());
        return words.get(randomIndex);
    }

    @Override
    public Optional<Word> findValidWord(String normalizedWord) {
        return wordRepository.findByNormalizedWord(normalizedWord);
    }
}

