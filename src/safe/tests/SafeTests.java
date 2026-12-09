package safe.tests;

import safe.model.Clue;
import safe.model.Difficulty;
import safe.model.EvalResult;
import safe.model.PuzzleLibrary;
import safe.model.PuzzleModel;
import safe.solver.ClueSolver;

import java.util.Arrays;
import java.util.List;

/**
 * Plain-main test suite for {@link ClueSolver#evaluate} and puzzle uniqueness.
 *
 * <p>Run:
 * <pre>
 *   javac -d out -sourcepath src src/safe/tests/SafeTests.java
 *   java  -cp out safe.tests.SafeTests
 * </pre>
 *
 * Exit code 0 = all pass; non-zero = failures.
 */
public final class SafeTests {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testEvaluateBasic();
        testEvaluateRepeatedDigitsInSecret();
        testEvaluateRepeatedDigitsInGuess();
        testEvaluateAllCorrect();
        testEvaluateNothingCorrect();
        testEvaluateLengthMismatch();
        testUniqueness();

        System.out.printf("%n=== Results: %d passed, %d failed ===%n", passed, failed);
        if (failed > 0) System.exit(1);
    }

    // =========================================================================
    // evaluate() tests
    // =========================================================================

    private static void testEvaluateBasic() {
        // Classic Mastermind example: secret=1236, guess=1246 → 3 placed, 0 misplaced
        assertEval("basic 3 placed",
            new int[]{1,2,3,6}, new int[]{1,2,4,6}, 3, 0);

        // secret=682, guess=682 → all placed
        assertEval("all placed 3-digit",
            new int[]{6,8,2}, new int[]{6,8,2}, 3, 0);

        // secret=042, guess=682 → 1 placed (2@2), 0 misplaced
        assertEval("clue E1 row1",
            new int[]{0,4,2}, new int[]{6,8,2}, 1, 0);

        // secret=042, guess=614 → 0 placed, 1 misplaced (4)
        assertEval("clue E1 row2",
            new int[]{0,4,2}, new int[]{6,1,4}, 0, 1);

        // secret=042, guess=206 → 0 placed, 2 misplaced (0, 2)
        assertEval("clue E1 row3",
            new int[]{0,4,2}, new int[]{2,0,6}, 0, 2);

        // secret=042, guess=738 → 0 placed, 0 misplaced
        assertEval("clue E1 row4",
            new int[]{0,4,2}, new int[]{7,3,8}, 0, 0);

        // secret=042, guess=780 → 0 placed, 1 misplaced (0)
        assertEval("clue E1 row5",
            new int[]{0,4,2}, new int[]{7,8,0}, 0, 1);
    }

    private static void testEvaluateRepeatedDigitsInSecret() {
        // secret=1122, guess=1122 → 4 placed
        assertEval("repeated all placed",
            new int[]{1,1,2,2}, new int[]{1,1,2,2}, 4, 0);

        // secret=1122, guess=2211 → 0 placed, 4 misplaced
        assertEval("repeated all misplaced",
            new int[]{1,1,2,2}, new int[]{2,2,1,1}, 0, 4);

        // secret=1122, guess=1111 → 2 placed (pos 0,1), 0 misplaced (no spare 1s in secret)
        assertEval("repeated secret over-count guard",
            new int[]{1,1,2,2}, new int[]{1,1,1,1}, 2, 0);

        // secret=0042, guess=0000 → 1 placed (pos 0), 1 misplaced (one 0 at pos 1/3)
        // Wait: secret has two 0s at pos 0,1; guess 0000:
        //   placed: pos0=0✓, pos1=0✓ → 2 placed
        //   misplaced: pos2 guess=0, remaining secret 0s: none left → 0
        //   pos3 guess=0 → 0 misplaced
        //   Total: 2 placed, 0 misplaced
        assertEval("repeated both",
            new int[]{0,0,4,2}, new int[]{0,0,0,0}, 2, 0);
    }

    private static void testEvaluateRepeatedDigitsInGuess() {
        // secret=1234, guess=1111 → 1 placed (pos0), 0 misplaced
        assertEval("repeated guess, one hit",
            new int[]{1,2,3,4}, new int[]{1,1,1,1}, 1, 0);

        // secret=1234, guess=4321 → 0 placed, 4 misplaced
        assertEval("reverse 4-digit",
            new int[]{1,2,3,4}, new int[]{4,3,2,1}, 0, 4);

        // secret=5555, guess=5555 → 4 placed
        assertEval("all same",
            new int[]{5,5,5,5}, new int[]{5,5,5,5}, 4, 0);

        // secret=1234, guess=5678 → 0 placed, 0 misplaced
        assertEval("disjoint",
            new int[]{1,2,3,4}, new int[]{5,6,7,8}, 0, 0);
    }

    private static void testEvaluateAllCorrect() {
        assertEval("5-digit all correct",
            new int[]{3,8,1,6,4}, new int[]{3,8,1,6,4}, 5, 0);
    }

    private static void testEvaluateNothingCorrect() {
        assertEval("5-digit nothing",
            new int[]{3,8,1,6,4}, new int[]{0,2,5,7,9}, 0, 0);
    }

    private static void testEvaluateLengthMismatch() {
        try {
            ClueSolver.evaluate(new int[]{1,2,3}, new int[]{1,2});
            fail("length mismatch: expected exception");
        } catch (IllegalArgumentException e) {
            pass("length mismatch throws IAE");
        }
    }

    // =========================================================================
    // Uniqueness tests
    // =========================================================================

    private static void testUniqueness() {
        List<PuzzleModel> catalog = PuzzleLibrary.getCatalog();
        System.out.println("\n--- Uniqueness check for " + catalog.size() + " bundled puzzles ---");
        for (PuzzleModel p : catalog) {
            List<int[]> solutions = ClueSolver.findAllSolutions(
                p.getCodeLength(), p.getClues());
            String name = p.getTitle() + " [" + p.getDifficulty().getLabel() + "]";
            if (solutions.size() == 1) {
                // Verify the unique solution is the actual secret
                int[] sol = solutions.get(0);
                if (Arrays.equals(sol, p.getSecret())) {
                    pass("unique + matches secret: " + name);
                } else {
                    fail("unique BUT solution doesn't match secret: " + name
                        + " solver=" + codeStr(sol)
                        + " secret=" + codeStr(p.getSecret()));
                }
            } else {
                fail("NOT unique (" + solutions.size() + " solutions): " + name);
            }
        }
    }

    // =========================================================================
    // Assertion helpers
    // =========================================================================

    private static void assertEval(String name, int[] secret, int[] guess,
                                    int expWell, int expMis) {
        EvalResult r = ClueSolver.evaluate(secret, guess);
        if (r.wellPlaced == expWell && r.misplaced == expMis) {
            pass(name);
        } else {
            fail(name + " → expected (" + expWell + "," + expMis
                + ") got (" + r.wellPlaced + "," + r.misplaced + ")"
                + " secret=" + codeStr(secret) + " guess=" + codeStr(guess));
        }
    }

    private static void pass(String name) {
        System.out.println("  [PASS] " + name);
        passed++;
    }

    private static void fail(String name) {
        System.err.println("  [FAIL] " + name);
        failed++;
    }

    private static String codeStr(int[] code) {
        StringBuilder sb = new StringBuilder();
        for (int d : code) sb.append(d);
        return sb.toString();
    }
}
