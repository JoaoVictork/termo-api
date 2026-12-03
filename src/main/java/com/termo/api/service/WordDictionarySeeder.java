package com.termo.api.service;

import com.termo.api.domain.TextNormalizer;
import com.termo.api.model.Word;
import com.termo.api.repository.WordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class WordDictionarySeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(WordDictionarySeeder.class);
    private static final String DEFAULT_DICTIONARY_PATH = "words/pt-br-5.txt";

    private final WordRepository wordRepository;

    public WordDictionarySeeder(WordRepository wordRepository) {
        this.wordRepository = wordRepository;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (wordRepository.count() > 0) {
            return;
        }

        ClassPathResource resource = new ClassPathResource(DEFAULT_DICTIONARY_PATH);
        Map<String, Word> uniqueWords = new LinkedHashMap<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                String display = TextNormalizer.toDisplay(trimmed);
                String normalized = TextNormalizer.normalize(display);
                if (normalized.length() != 5 || display.length() != 5 || !TextNormalizer.isOnlyLetters(normalized)) {
                    continue;
                }
                uniqueWords.putIfAbsent(normalized, new Word(display, normalized, true));
            }
        }

        wordRepository.saveAll(uniqueWords.values());
        log.info("Dicionário inicial carregado com {} palavras de 5 letras.", uniqueWords.size());
    }
}

