package com.termo.api.exception;

import java.util.UUID;

public class GameAlreadyFinishedException extends RuntimeException {

    public GameAlreadyFinishedException(UUID gameId) {
        super("A partida já foi finalizada: " + gameId);
    }
}

