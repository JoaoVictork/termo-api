package com.termo.api.controller;

import com.termo.api.model.Game;
import com.termo.api.model.Word;
import com.termo.api.repository.GameRepository;
import com.termo.api.repository.WordRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GameControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WordRepository wordRepository;

    @Autowired
    private GameRepository gameRepository;

    @Test
    void shouldStartAndFetchNewGameWithoutRevealingSecretWord() throws Exception {
        String responseJson = mockMvc.perform(post("/api/games"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.gameId").isNotEmpty())
                .andExpect(jsonPath("$.status", is("IN_PROGRESS")))
                .andExpect(jsonPath("$.wordLength", is(5)))
                .andExpect(jsonPath("$.maxAttempts", is(6)))
                .andExpect(jsonPath("$.attemptsUsed", is(0)))
                .andExpect(jsonPath("$.remainingAttempts", is(6)))
                .andExpect(jsonPath("$.attempts", hasSize(0)))
                .andExpect(jsonPath("$.secretWord").doesNotExist())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String gameId = responseJson.split("\"gameId\":\"")[1].split("\"")[0];

        mockMvc.perform(get("/api/games/{id}", gameId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameId", is(gameId)))
                .andExpect(jsonPath("$.status", is("IN_PROGRESS")))
                .andExpect(jsonPath("$.secretWord").doesNotExist());
    }

    @Test
    void shouldWinGameWithUnaccentedGuessAndBlockFurtherGuesses() throws Exception {
        Word target = wordRepository.findByNormalizedWord("ORGAO").orElseThrow();
        Game game = gameRepository.save(new Game(target, Game.DEFAULT_MAX_ATTEMPTS));

        // Palpite sem acento deve casar com ÓRGÃO e vencer a partida
        mockMvc.perform(post("/api/games/{id}/guesses", game.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"word\":\"orgao\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("WON")))
                .andExpect(jsonPath("$.attemptsUsed", is(1)))
                .andExpect(jsonPath("$.remainingAttempts", is(5)))
                .andExpect(jsonPath("$.secretWord", is("ÓRGÃO")))
                .andExpect(jsonPath("$.attempts[0].word", is("ÓRGÃO")))
                .andExpect(jsonPath("$.attempts[0].feedback[0].status", is("CORRECT")));

        // Tentar enviar outro palpite após vencer retorna 409 Conflict
        mockMvc.perform(post("/api/games/{id}/guesses", game.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"word\":\"TERMO\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldLoseGameAfterSixWrongAttemptsAndRevealSecretWord() throws Exception {
        Word target = wordRepository.findByNormalizedWord("TERMO").orElseThrow();
        Game game = gameRepository.save(new Game(target, Game.DEFAULT_MAX_ATTEMPTS));

        for (int i = 1; i <= 5; i++) {
            mockMvc.perform(post("/api/games/{id}/guesses", game.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"word\":\"CASAL\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status", is("IN_PROGRESS")))
                    .andExpect(jsonPath("$.attemptsUsed", is(i)))
                    .andExpect(jsonPath("$.secretWord").doesNotExist());
        }

        mockMvc.perform(post("/api/games/{id}/guesses", game.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"word\":\"CASAL\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("LOST")))
                .andExpect(jsonPath("$.attemptsUsed", is(6)))
                .andExpect(jsonPath("$.remainingAttempts", is(0)))
                .andExpect(jsonPath("$.secretWord", is("TERMO")));
    }

    @Test
    void shouldRejectInvalidGuessesAndUnknownGame() throws Exception {
        Word target = wordRepository.findByNormalizedWord("TERMO").orElseThrow();
        Game game = gameRepository.save(new Game(target, Game.DEFAULT_MAX_ATTEMPTS));

        mockMvc.perform(post("/api/games/{id}/guesses", game.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"word\":\"OI\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/games/{id}/guesses", game.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"word\":\"ZZZZZ\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/games/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}

