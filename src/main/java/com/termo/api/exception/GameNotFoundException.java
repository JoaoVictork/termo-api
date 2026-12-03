package com.termo.api.exception;

import java.util.UUID;

public class GameNotFoundException extends RuntimeException {

    public GameNotFoundException(UUID gameId) {
        super("Partida não encontrada: " + gameId);
    }
}

