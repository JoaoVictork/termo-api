package com.termo.api.service;

import com.termo.api.model.Word;

import java.util.Optional;

/**
 * Contrato para fonte de palavras do jogo.
 * Permite trocar ou combinar banco local, arquivos ou APIs externas no futuro.
 */
public interface WordProvider {

    Word pickRandomPlayableWord(int wordLength);

    Optional<Word> findValidWord(String normalizedWord);
}

