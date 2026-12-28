package com.example.bowling.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class GameScoringTest {

    private final Game game = new Game("test");

    private void rollMany(int times, int pins) {
        for (int i = 0; i < times; i++) {
            game.roll(pins);
        }
    }

    @Test
    void newGameScoresZero() {
        assertEquals(0, game.getScore());
        assertFalse(game.isComplete());
    }

    @Test
    void gutterGame() {
        rollMany(20, 0);
        assertEquals(0, game.getScore());
        assertTrue(game.isComplete());
    }

    @Test
    void allOnes() {
        rollMany(20, 1);
        assertEquals(20, game.getScore());
    }

    @Test
    void oneSpare() {
        game.roll(5);
        game.roll(5);
        game.roll(3);
        rollMany(17, 0);
        assertEquals(16, game.getScore());
    }

    @Test
    void oneStrike() {
        game.roll(10);
        game.roll(3);
        game.roll(4);
        rollMany(16, 0);
        assertEquals(24, game.getScore());
    }

    @Test
    void perfectGame() {
        rollMany(12, 10);
        assertEquals(300, game.getScore());
        assertTrue(game.isComplete());
    }

    @Test
    void allSparesWithFiveBonus() {
        rollMany(21, 5);
        assertEquals(150, game.getScore());
        assertTrue(game.isComplete());
    }

    @Test
    void tenthFrameOpenEndsAfterTwoRolls() {
        rollMany(18, 0);
        game.roll(3);
        game.roll(4);
        assertTrue(game.isComplete());
        assertEquals(7, game.getScore());
    }

    @Test
    void runningScoreBeforeBonusRollsAreThrown() {
        game.roll(10);
        assertEquals(10, game.getScore());
        game.roll(4);
        assertEquals(18, game.getScore());
    }

    @Test
    @Tag("stretch")
    void rejectsPinsOutOfRange() {
        assertThrows(IllegalArgumentException.class, () -> game.roll(-1));
        assertThrows(IllegalArgumentException.class, () -> game.roll(11));
    }

    @Test
    @Tag("stretch")
    void rejectsFrameOverTenPins() {
        game.roll(7);
        assertThrows(IllegalArgumentException.class, () -> game.roll(4));
    }

    @Test
    @Tag("stretch")
    void rejectsRollAfterGameComplete() {
        rollMany(20, 0);
        assertThrows(IllegalStateException.class, () -> game.roll(0));
    }

    @Test
    @Tag("stretch")
    void tenthFrameStrikeResetsPins() {
        rollMany(18, 0);
        game.roll(10);
        game.roll(10);
        game.roll(10);
        assertEquals(30, game.getScore());
        assertTrue(game.isComplete());
    }
}
