package com.termo.api.domain;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

public final class TextNormalizer {

    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern ONLY_ASCII_LETTERS = Pattern.compile("^[A-Z]+$");
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private TextNormalizer() {
    }

    /**
     * Normaliza uma palavra removendo acentos e cedilha (ex: "ÓRGÃO" -> "ORGAO", "AÇUDE" -> "ACUDE")
     * para comparação no padrão do Termo.
     */
    public static String normalize(String input) {
        if (input == null) {
            return "";
        }
        String trimmed = input.trim().toUpperCase(PT_BR);
        String decomposed = Normalizer.normalize(trimmed, Normalizer.Form.NFD);
        return COMBINING_MARKS.matcher(decomposed).replaceAll("");
    }

    /**
     * Mantém acentos em forma composta (NFC) e maiúscula para exibição no tabuleiro.
     */
    public static String toDisplay(String input) {
        if (input == null) {
            return "";
        }
        return Normalizer.normalize(input.trim().toUpperCase(PT_BR), Normalizer.Form.NFC);
    }

    public static boolean isOnlyLetters(String normalizedWord) {
        return normalizedWord != null && ONLY_ASCII_LETTERS.matcher(normalizedWord).matches();
    }
}

