package com.termo.api.controller;

import com.termo.api.dto.GameResponse;
import com.termo.api.dto.GuessRequest;
import com.termo.api.service.GameService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping
    public ResponseEntity<GameResponse> startGame() {
        GameResponse game = gameService.startNewGame();
        return ResponseEntity.status(HttpStatus.CREATED).body(game);
    }

    @GetMapping("/{gameId}")
    public ResponseEntity<GameResponse> getGame(@PathVariable UUID gameId) {
        return ResponseEntity.ok(gameService.getGame(gameId));
    }

    @PostMapping("/{gameId}/guesses")
    public ResponseEntity<GameResponse> submitGuess(
            @PathVariable UUID gameId,
            @Valid @RequestBody GuessRequest request
    ) {
        return ResponseEntity.ok(gameService.submitGuess(gameId, request.word()));
    }
}

