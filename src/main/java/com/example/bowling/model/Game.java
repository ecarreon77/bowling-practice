package com.example.bowling.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A single ten-pin bowling game. Serialised to JSON as {"id", "rolls", "score", "complete"}.
 */
public class Game {

    private final String id;
    private final List<Integer> rolls = new ArrayList<>();

    public Game(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public List<Integer> getRolls() {
        return List.copyOf(rolls);
    }

    /**
     * Records a roll.
     *
     * Stretch: throw IllegalArgumentException if pins is outside 0..10 or more than are
     * standing, and IllegalStateException if the game is already complete.
     */
    public void roll(int pins) {

        if (isComplete()) {
            throw new IllegalStateException("Game is already complete");
        }

        if (pins < 0 || pins > 10) {
            throw new IllegalArgumentException("Pins must be between 0 and 10");
        }

        int frame = 1;
        int index = 0;

        // Determine the current frame.
        while (frame < 10 && index < rolls.size()) {
            int first = rolls.get(index);

            if (first == 10) {
                index++;
            } else {
                if (index + 1 >= rolls.size()) {
                    break;
                }
                index += 2;
            }

            frame++;
        }

        // Validate pins standing in the current frame.
        if (frame < 10) {
            if (index < rolls.size()) {
                int first = rolls.get(index);

                if (first != 10 && pins + first > 10) {
                    throw new IllegalArgumentException(
                            "Cannot knock down more pins than are standing");
                }
            }
        } else {
            // Tenth frame validation.
            int remaining = rolls.size() - index;

            if (remaining == 0) {
                // First roll of the tenth frame.
                rolls.add(pins);
                return;
            }

            if (remaining == 1) {
                int first = rolls.get(index);

                if (first != 10 && first + pins > 10) {
                    throw new IllegalArgumentException(
                            "Cannot knock down more pins than are standing");
                }

                rolls.add(pins);
                return;
            }

            // Bonus roll after a spare or strike.
            int first = rolls.get(index);
            int second = rolls.get(index + 1);

            if (first == 10 && second < 10) {
                if (second + pins > 10) {
                    throw new IllegalArgumentException(
                            "Cannot knock down more pins than are standing");
                }
            } else if (first != 10 && first + second == 10) {
                // Spare bonus: fresh rack.
            } else if (first == 10 && second == 10) {
                // Strike bonus: fresh rack.
            } else {
                throw new IllegalStateException("Invalid tenth frame");
            }

            rolls.add(pins);
            return;
        }

        rolls.add(pins);
    }

    /** Running score. Bonus rolls not yet thrown count as 0. */
    public int getScore() {
        int score = 0;
        int rollIndex = 0;

        for (int frame = 0; frame < 10; frame++) {

            if (rollIndex >= rolls.size()) {
                break;
            }

            int first = rolls.get(rollIndex);

            if (first == 10) {
                // Strike.
                score += 10;

                if (rollIndex + 1 < rolls.size()) {
                    score += rolls.get(rollIndex + 1);
                }

                if (rollIndex + 2 < rolls.size()) {
                    score += rolls.get(rollIndex + 2);
                }

                rollIndex++;

            } else {

                int second = 0;

                if (rollIndex + 1 < rolls.size()) {
                    second = rolls.get(rollIndex + 1);
                }

                int frameScore = first + second;

                if (frameScore == 10) {
                    // Spare.
                    score += 10;

                    if (rollIndex + 2 < rolls.size()) {
                        score += rolls.get(rollIndex + 2);
                    }
                } else {
                    // Open frame.
                    score += frameScore;
                }

                rollIndex += 2;
            }
        }

        return score;
    }

    /** True once all ten frames, including any tenth-frame bonus rolls, have been thrown. */
    public boolean isComplete() {

        int rollIndex = 0;

        // First nine frames.
        for (int frame = 0; frame < 9; frame++) {

            if (rollIndex >= rolls.size()) {
                return false;
            }

            if (rolls.get(rollIndex) == 10) {
                rollIndex++;
            } else {
                if (rollIndex + 1 >= rolls.size()) {
                    return false;
                }
                rollIndex += 2;
            }
        }

        // Tenth frame.
        int remaining = rolls.size() - rollIndex;

        if (remaining < 2) {
            return false;
        }

        int first = rolls.get(rollIndex);
        int second = rolls.get(rollIndex + 1);

        if (first == 10 || first + second == 10) {
            return remaining >= 3;
        }

        return true;
    }
}
