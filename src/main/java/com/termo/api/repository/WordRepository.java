package com.termo.api.repository;

import com.termo.api.model.Word;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WordRepository extends JpaRepository<Word, Long> {

    Optional<Word> findByNormalizedWord(String normalizedWord);

    List<Word> findByWordLengthAndPlayableTrue(int wordLength);

    boolean existsByNormalizedWord(String normalizedWord);
}

