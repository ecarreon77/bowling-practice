package com.example.bowling.service;

import com.example.bowling.model.Game;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Service;

@Service
public class GameService {

    private final ConcurrentMap<String, Game> games =
            new ConcurrentHashMap<>();

    /** Creates and stores a new game with a unique id. */
    public Game create() {
        // TODO
        String id = UUID.randomUUID().toString();

        Game game = new Game(id);

        games.put(id, game);

        return game;
    }

    public List<Game> findAll() {
        // TODO
        return List.copyOf(games.values());
    }

    public Optional<Game> findById(String id) {
        // TODO
        return Optional.ofNullable(games.get(id));
    }

    /**
     * Adds a roll to the game.
     *
     * @throws GameNotFoundException if no game has this id
     */
    public Game roll(String id, int pins) {
        // TODO
        Game game = games.get(id);

        if (game == null) {
            throw new GameNotFoundException(id);
        }

        game.roll(pins);

        return game;
    }
}
