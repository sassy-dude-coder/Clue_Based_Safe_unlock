package safe.model;

import safe.solver.ClueSolver;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

/**
 * Catalog of all bundled puzzles, validated for uniqueness at class-load time.
 *
 * <h3>Adding new puzzles</h3>
 * Call {@link #build} with the secret, then chain {@code .clue(sample, placed, misplaced)}
 * and finally {@code .finish(title, difficulty)} — or add a hand-crafted entry
 * to the static initialiser below.
 */
public final class PuzzleLibrary {

    private static final Logger LOG = Logger.getLogger(PuzzleLibrary.class.getName());

    // The shared immutable catalog built at class-load time
    private static final List<PuzzleModel> CATALOG;

    static {
        List<PuzzleModel> list = new ArrayList<>();

        // ------------------------------------------------------------------
        // EASY – 3-digit codes
        // ------------------------------------------------------------------

        // Puzzle E1 – secret 042
        list.add(build(new int[]{0, 4, 2})
            .clue(new int[]{6, 8, 2}, 1, 0)   // 2 correct+placed
            .clue(new int[]{6, 1, 4}, 0, 1)   // 4 misplaced
            .clue(new int[]{2, 0, 6}, 0, 2)   // 2, 0 misplaced
            .clue(new int[]{7, 3, 8}, 0, 0)   // nothing
            .clue(new int[]{7, 8, 0}, 0, 1)   // 0 misplaced
            .finish("Classic Vault", Difficulty.EASY));

        // Puzzle E2 – secret 317
        list.add(build(new int[]{3, 1, 7})
            .clue(new int[]{1, 3, 5}, 0, 2)   // 1,3 misplaced
            .clue(new int[]{3, 5, 6}, 1, 0)   // 3 placed
            .clue(new int[]{0, 7, 1}, 0, 2)   // 7,1 misplaced
            .clue(new int[]{9, 4, 8}, 0, 0)   // nothing
            .clue(new int[]{2, 1, 7}, 2, 0)   // 1,7 placed (distinguishes 317 from 310)
            .finish("Amber Dial", Difficulty.EASY));

        // Puzzle E3 – secret 805
        list.add(build(new int[]{8, 0, 5})
            .clue(new int[]{8, 6, 2}, 1, 0)   // 8 placed
            .clue(new int[]{0, 5, 8}, 0, 3)   // all misplaced
            .clue(new int[]{9, 1, 3}, 0, 0)   // nothing
            .clue(new int[]{4, 0, 1}, 1, 0)   // 0 placed
            .finish("Iron Door", Difficulty.EASY));

        // ------------------------------------------------------------------
        // MEDIUM – 4-digit codes
        // ------------------------------------------------------------------

        // Puzzle M1 – secret 2841
        list.add(build(new int[]{2, 8, 4, 1})
            .clue(new int[]{5, 6, 1, 7}, 0, 1)   // 1 misplaced
            .clue(new int[]{2, 3, 0, 9}, 1, 0)   // 2 placed
            .clue(new int[]{8, 2, 4, 6}, 1, 2)   // 4 placed, 2+8 misplaced
            .clue(new int[]{1, 8, 7, 4}, 1, 2)   // 4 placed, 1+8 misplaced
            .clue(new int[]{6, 5, 3, 1}, 1, 0)   // 1 placed
            .finish("Brass Combination", Difficulty.MEDIUM));

        // Puzzle M2 – secret 6390
        list.add(build(new int[]{6, 3, 9, 0})
            .clue(new int[]{6, 0, 4, 5}, 1, 1)   // 6 placed, 0 misplaced
            .clue(new int[]{3, 9, 6, 0}, 1, 3)   // 0 placed, 3+9+6 misplaced
            .clue(new int[]{1, 2, 9, 7}, 1, 0)   // 9 placed
            .clue(new int[]{5, 3, 1, 0}, 2, 0)   // 3+0 placed
            .finish("Steel Lockbox", Difficulty.MEDIUM));

        // Puzzle M3 – secret 5072
        list.add(build(new int[]{5, 0, 7, 2})
            .clue(new int[]{5, 3, 1, 8}, 1, 0)   // 5 placed
            .clue(new int[]{0, 7, 2, 5}, 0, 4)   // all misplaced
            .clue(new int[]{4, 0, 9, 3}, 1, 0)   // 0 placed
            .clue(new int[]{5, 0, 2, 7}, 2, 2)   // 5+0 placed, 2+7 misplaced
            .finish("Double Bolt", Difficulty.MEDIUM));

        // ------------------------------------------------------------------
        // HARD – 5-digit codes
        // ------------------------------------------------------------------

        // Puzzle H1 – secret 38164
        list.add(build(new int[]{3, 8, 1, 6, 4})
            .clue(new int[]{3, 0, 1, 9, 2}, 2, 0)   // 3,1 placed
            .clue(new int[]{7, 8, 5, 6, 4}, 3, 0)   // 8,6,4 placed
            .clue(new int[]{1, 3, 8, 0, 5}, 0, 3)   // 1,3,8 misplaced
            .clue(new int[]{2, 7, 0, 1, 6}, 0, 2)   // 1,6 misplaced
            .clue(new int[]{3, 8, 0, 4, 1}, 2, 2)   // 3,8 placed; 1,4 misplaced
            .finish("Master Vault", Difficulty.HARD));

        // Puzzle H2 – secret 70493
        list.add(build(new int[]{7, 0, 4, 9, 3})
            .clue(new int[]{7, 2, 4, 5, 1}, 2, 0)   // 7,4 placed
            .clue(new int[]{0, 7, 9, 4, 3}, 1, 4)   // 3 placed; 0,7,9,4 misplaced
            .clue(new int[]{1, 0, 6, 9, 3}, 3, 0)   // 0,9,3 placed
            .clue(new int[]{7, 5, 4, 9, 8}, 3, 0)   // 7,4,9 placed
            .clue(new int[]{2, 0, 4, 3, 9}, 2, 2)   // 0,4 placed; 3+9 misplaced
            .finish("Titan's Keep", Difficulty.HARD));

        // Validate all puzzles
        for (PuzzleModel p : list) {
            if (!ClueSolver.isUnique(p.getSecret(), p.getClues())) {
                LOG.warning("Puzzle '" + p.getTitle()
                        + "' does NOT have a unique solution – check clue set!");
            } else {
                LOG.fine("Puzzle '" + p.getTitle() + "' verified unique.");
            }
        }

        CATALOG = List.copyOf(list);
    }

    private PuzzleLibrary() { /* static catalog only */ }

    /** @return the full immutable puzzle catalog */
    public static List<PuzzleModel> getCatalog() {
        return CATALOG;
    }

    /** @return the puzzle at the given index */
    public static PuzzleModel get(int index) {
        return CATALOG.get(index);
    }

    /** @return total number of bundled puzzles */
    public static int size() {
        return CATALOG.size();
    }

    // -------------------------------------------------------------------------
    // Fluent builder
    // -------------------------------------------------------------------------

    /** Starts building a puzzle with the given secret. */
    public static Builder build(int[] secret) {
        return new Builder(secret);
    }

    /** Fluent builder for {@link PuzzleModel}. */
    public static final class Builder {
        private final int[]      secret;
        private final List<Clue> clues = new ArrayList<>();

        private Builder(int[] secret) { this.secret = secret.clone(); }

        /**
         * Adds a clue to this puzzle.
         *
         * @param sample     sample digit array (must match secret length)
         * @param placed     correctly placed count
         * @param misplaced  correctly misplaced count
         * @return this builder
         */
        public Builder clue(int[] sample, int placed, int misplaced) {
            clues.add(new Clue(sample, placed, misplaced));
            return this;
        }

        /**
         * Finalises and returns the {@link PuzzleModel}.
         *
         * @param title      human-readable title
         * @param difficulty puzzle difficulty
         * @return the built model
         */
        public PuzzleModel finish(String title, Difficulty difficulty) {
            return new PuzzleModel(title, difficulty, secret, clues);
        }
    }
}
