package safe.solver;

import safe.model.Clue;
import safe.model.EvalResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Core logic engine: evaluates a guess against a secret code and verifies
 * puzzle uniqueness by brute-force enumeration.
 *
 * <h3>Repeated-digit rule</h3>
 * Follows standard Mastermind:
 * <ol>
 *   <li>First count well-placed digits (same value, same index).</li>
 *   <li>Then count misplaced: for each position not already counted as
 *       well-placed, check if the guess digit appears anywhere in the secret
 *       (also not already consumed). Each secret digit may be consumed
 *       at most once.</li>
 * </ol>
 */
public final class ClueSolver {

    private ClueSolver() { /* utility class */ }

    // -------------------------------------------------------------------------
    // Evaluation
    // -------------------------------------------------------------------------

    /**
     * Computes the Mastermind-style feedback for {@code guess} against
     * {@code secret}.
     *
     * @param secret the hidden code
     * @param guess  the code being evaluated (must have the same length)
     * @return an {@link EvalResult} with wellPlaced and misplaced counts
     * @throws IllegalArgumentException if lengths differ
     */
    public static EvalResult evaluate(int[] secret, int[] guess) {
        if (secret.length != guess.length) {
            throw new IllegalArgumentException(
                "Secret and guess must have the same length. "
                + "secret.length=" + secret.length + " guess.length=" + guess.length);
        }
        int len = secret.length;
        boolean[] secretUsed = new boolean[len];
        boolean[] guessUsed  = new boolean[len];

        int wellPlaced = 0;
        // Pass 1: well-placed
        for (int i = 0; i < len; i++) {
            if (secret[i] == guess[i]) {
                wellPlaced++;
                secretUsed[i] = true;
                guessUsed[i]  = true;
            }
        }

        int misplaced = 0;
        // Pass 2: misplaced
        for (int i = 0; i < len; i++) {
            if (guessUsed[i]) continue;
            for (int j = 0; j < len; j++) {
                if (!secretUsed[j] && guess[i] == secret[j]) {
                    misplaced++;
                    secretUsed[j] = true;
                    break;
                }
            }
        }

        return new EvalResult(wellPlaced, misplaced);
    }

    // -------------------------------------------------------------------------
    // Constraint check
    // -------------------------------------------------------------------------

    /**
     * Returns {@code true} if {@code candidate} is consistent with every clue.
     *
     * @param candidate the code to test
     * @param clues     list of clues to check against
     * @return true if the candidate satisfies all clues
     */
    public static boolean satisfiesAllClues(int[] candidate, List<Clue> clues) {
        for (Clue clue : clues) {
            EvalResult r = evaluate(candidate, clue.getSampleDigits());
            if (r.wellPlaced != clue.getCorrectPlaced()
                    || r.misplaced != clue.getCorrectMisplaced()) {
                return false;
            }
        }
        return true;
    }

    // -------------------------------------------------------------------------
    // Uniqueness solver
    // -------------------------------------------------------------------------

    /**
     * Returns all codes of the given {@code length} (0-padded) that satisfy
     * all clues.
     *
     * @param length number of digits in the code
     * @param clues  list of clues that constrain the solution space
     * @return list of valid codes; an empty list means over-constrained
     */
    public static List<int[]> findAllSolutions(int length, List<Clue> clues) {
        List<int[]> solutions = new ArrayList<>();
        int total = pow10(length);
        int[] candidate = new int[length];

        for (int n = 0; n < total; n++) {
            // Fill candidate digits (with leading-zero support)
            int tmp = n;
            for (int i = length - 1; i >= 0; i--) {
                candidate[i] = tmp % 10;
                tmp /= 10;
            }
            if (satisfiesAllClues(candidate, clues)) {
                solutions.add(candidate.clone());
            }
        }
        return solutions;
    }

    /**
     * Verifies that the given puzzle (secret + clues) has exactly one solution.
     *
     * @param secret the intended solution
     * @param clues  the puzzle's clue set
     * @return {@code true} if unique
     */
    public static boolean isUnique(int[] secret, List<Clue> clues) {
        List<int[]> solutions = findAllSolutions(secret.length, clues);
        return solutions.size() == 1;
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static int pow10(int exp) {
        int result = 1;
        for (int i = 0; i < exp; i++) result *= 10;
        return result;
    }
}
