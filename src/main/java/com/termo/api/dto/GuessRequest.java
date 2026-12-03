package com.termo.api.dto;

import jakarta.validation.constraints.NotBlank;

public record GuessRequest(
        @NotBlank(message = "Informe uma palavra para o palpite.")
        String word
) {
}

