package com.example.bowling.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.bowling.model.Game;
import org.junit.jupiter.api.Test;

class GameServiceTest {

    private final GameService service = new GameService();

    @Test
    void createGivesEachGameAUniqueId() {
        Game first = service.create();
        Game second = service.create();
        assertNotEquals(first.getId(), second.getId());
        assertEquals(2, service.findAll().size());
    }

    @Test
    void findByIdReturnsEmptyForUnknownId() {
        assertTrue(service.findById("nope").isEmpty());
    }

    @Test
    void rollAddsToTheStoredGame() {
        Game game = service.create();
        Game updated = service.roll(game.getId(), 6);
        assertEquals(6, updated.getScore());
        assertEquals(6, service.findById(game.getId()).orElseThrow().getScore());
    }

    @Test
    void rollOnUnknownGameThrows() {
        assertThrows(GameNotFoundException.class, () -> service.roll("nope", 3));
    }
}
