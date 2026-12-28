package com.example.bowling.controller;

import com.example.bowling.model.Game;
import com.example.bowling.service.GameNotFoundException;
import com.example.bowling.service.GameService;

import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    /** 201 Created, Location: /games/{id}, body = new game. */
    @PostMapping
    public ResponseEntity<Game> create() {
        // TODO
        Game game = gameService.create();

        return ResponseEntity
                .created(URI.create("/games/" + game.getId()))
                .body(game);
    }

    /** 200 OK with all games. */
    @GetMapping
    public ResponseEntity<List<Game>> findAll() {
        // TODO
        return ResponseEntity.ok(gameService.findAll());
    }

    /** 200 OK with the game, or 404 Not Found. */
    @GetMapping("/{id}")
    public ResponseEntity<Game> findById(@PathVariable String id) {
        // TODO
        return gameService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** Calls gameService.roll(id, pins). 200 OK with the updated game, or 404 Not Found. */
    @PostMapping("/{id}/roll/{pins}")
    public ResponseEntity<Game> roll(@PathVariable String id, @PathVariable int pins) {
        // TODO
        try {
            return ResponseEntity.ok(gameService.roll(id, pins));
        } catch (GameNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
