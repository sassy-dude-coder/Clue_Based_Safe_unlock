package safe.solver;

import safe.model.Clue;
import safe.model.Difficulty;
import safe.model.PuzzleModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Generates random puzzles that are guaranteed to have exactly one solution.
 *
 * <h3>Algorithm</h3>
 * <ol>
 *   <li>Pick a random secret code of the requested length.</li>
 *   <li>Generate random sample codes and compute their Mastermind feedback
 *       against the secret.</li>
 *   <li>Add clues one at a time until the brute-force solver reports exactly
 *       one solution, or a maximum clue count is reached.</li>
 * </ol>
 */
public final class RandomPuzzleGenerator {

    /** Maximum clues to add before giving up (prevents infinite loops). */
    private static final int MAX_CLUES = 10;

    private final Random rng;

    public RandomPuzzleGenerator() {
        this(new Random());
    }

    public RandomPuzzleGenerator(long seed) {
        this(new Random(seed));
    }

    private RandomPuzzleGenerator(Random rng) {
        this.rng = rng;
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Generates a random puzzle for the given difficulty.
     *
     * @param difficulty the difficulty (determines code length)
     * @return a new {@link PuzzleModel} with exactly one solution
     * @throws IllegalStateException if a unique puzzle cannot be built
     *         within the clue limit
     */
    public PuzzleModel generate(Difficulty difficulty) {
        int len = difficulty.getCodeLength();
        int[] secret = randomCode(len);

        List<Clue> clues = new ArrayList<>();

        // Keep adding distinct sample codes until solution is unique
        for (int attempt = 0; attempt < MAX_CLUES * 3 && clues.size() < MAX_CLUES; attempt++) {
            int[] sample = randomCode(len);
            if (isDuplicate(sample, clues)) continue;

            var result = ClueSolver.evaluate(secret, sample);
            clues.add(new Clue(sample, result.wellPlaced, result.misplaced));

            if (ClueSolver.isUnique(secret, clues)) {
                return new PuzzleModel("Random " + difficulty.getLabel(),
                                       difficulty, secret, clues);
            }
        }

        throw new IllegalStateException(
            "Could not generate a unique puzzle within clue budget.");
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private int[] randomCode(int len) {
        int[] code = new int[len];
        for (int i = 0; i < len; i++) {
            code[i] = rng.nextInt(10);
        }
        return code;
    }

    private static boolean isDuplicate(int[] sample, List<Clue> clues) {
        for (Clue c : clues) {
            int[] s = c.getSampleDigits();
            boolean same = true;
            for (int i = 0; i < s.length; i++) {
                if (s[i] != sample[i]) { same = false; break; }
            }
            if (same) return true;
        }
        return false;
    }
}
