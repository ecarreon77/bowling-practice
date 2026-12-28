package com.example.bowling.service;

public class GameNotFoundException extends RuntimeException {

    public GameNotFoundException(String id) {
        super("Game not found: " + id);
    }
}
