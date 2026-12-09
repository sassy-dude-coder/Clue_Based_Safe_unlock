package safe.model;

import safe.solver.ClueSolver;

import java.util.List;

/**
 * Holds all state for one active puzzle: the secret code, the clue set,
 * attempt tracking, hint tracking, and elapsed time.
 * <p>
 * This is the "M" in the MVC. The UI reads from this model and calls mutating
 * methods; the model itself is free of Swing imports.
 */
public final class PuzzleModel {

    // -------------------------------------------------------------------------
    // Configuration constants
    // -------------------------------------------------------------------------

    /** Default maximum number of attempts before the player is locked out. */
    public static final int DEFAULT_MAX_ATTEMPTS = 5;

    /** Maximum hints the player may use per puzzle. */
    public static final int MAX_HINTS = 2;

    // -------------------------------------------------------------------------
    // Fields
    // -------------------------------------------------------------------------

    private final String   title;
    private final Difficulty difficulty;
    private final int[]    secret;
    private final List<Clue> clues;

    private final int maxAttempts;
    private int       attemptsUsed   = 0;
    private int       hintsUsed      = 0;
    private boolean   solved         = false;
    private boolean   lockedOut      = false;
    private long      startTimeMs    = 0;
    private long      elapsedMs      = 0;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Creates a PuzzleModel.
     *
     * @param title       human-readable puzzle name
     * @param difficulty  easy / medium / hard
     * @param secret      the hidden code digits
     * @param clues       list of clues that (should) uniquely identify secret
     * @param maxAttempts maximum number of attempts before lockout
     */
    public PuzzleModel(String title, Difficulty difficulty,
                       int[] secret, List<Clue> clues, int maxAttempts) {
        this.title       = title;
        this.difficulty  = difficulty;
        this.secret      = secret.clone();
        this.clues       = List.copyOf(clues);
        this.maxAttempts = maxAttempts;
    }

    /** Convenience constructor using {@link #DEFAULT_MAX_ATTEMPTS}. */
    public PuzzleModel(String title, Difficulty difficulty,
                       int[] secret, List<Clue> clues) {
        this(title, difficulty, secret, clues, DEFAULT_MAX_ATTEMPTS);
    }

    // -------------------------------------------------------------------------
    // Life-cycle
    // -------------------------------------------------------------------------

    /** Starts (or restarts) the timer and resets attempt/hint counts. */
    public void startTimer() {
        startTimeMs  = System.currentTimeMillis();
        elapsedMs    = 0;
    }

    /** Snapshots the elapsed time. Call before showing the score. */
    public void stopTimer() {
        if (startTimeMs > 0) {
            elapsedMs = System.currentTimeMillis() - startTimeMs;
        }
    }

    // -------------------------------------------------------------------------
    // Attempt submission
    // -------------------------------------------------------------------------

    /**
     * Result of a single attempt submission.
     */
    public enum SubmitResult {
        /** The guess matches the secret – puzzle solved. */
        CORRECT,
        /** The guess is wrong; there are still attempts left. */
        WRONG,
        /** The guess is wrong and no attempts remain. */
        LOCKED_OUT
    }

    /**
     * Submits a player's guess and updates internal state accordingly.
     *
     * @param guess the digits entered by the player
     * @return the outcome of this submission
     */
    public SubmitResult submit(int[] guess) {
        if (solved || lockedOut) return SubmitResult.LOCKED_OUT;

        attemptsUsed++;
        EvalResult r = ClueSolver.evaluate(secret, guess);
        if (r.wellPlaced == secret.length) {
            solved = true;
            stopTimer();
            return SubmitResult.CORRECT;
        }
        if (attemptsUsed >= maxAttempts) {
            lockedOut = true;
            stopTimer();
            return SubmitResult.LOCKED_OUT;
        }
        return SubmitResult.WRONG;
    }

    /**
     * Evaluates a guess without consuming an attempt (used for per-attempt
     * feedback display).
     *
     * @param guess the digits to evaluate
     * @return Mastermind-style result
     */
    public EvalResult evaluate(int[] guess) {
        return ClueSolver.evaluate(secret, guess);
    }

    // -------------------------------------------------------------------------
    // Hint system
    // -------------------------------------------------------------------------

    /**
     * Returns a hint string without costing an attempt.
     * Decrements the hint budget.
     *
     * @param position 0-based dial position the hint focuses on
     * @return a descriptive hint string, or a message if no hints remain
     */
    public String requestHint(int position) {
        if (hintsUsed >= MAX_HINTS) {
            return "No hints remaining.";
        }
        hintsUsed++;
        int digit = secret[position];
        // Reveal parity of the digit at the chosen position
        String parity = (digit % 2 == 0) ? "even" : "odd";
        return "Digit " + (position + 1) + " is " + parity
                + ". (" + (MAX_HINTS - hintsUsed) + " hint(s) left)";
    }

    // -------------------------------------------------------------------------
    // Scoring
    // -------------------------------------------------------------------------

    /**
     * Computes a score from 0–1000 based on attempts, hints, and time.
     *
     * @return integer score
     */
    public int computeScore() {
        if (!solved) return 0;
        int attemptPenalty = (attemptsUsed - 1) * 100;
        int hintPenalty    = hintsUsed * 80;
        long timeSec       = elapsedMs / 1000;
        int timePenalty    = (int) Math.min(200, timeSec * 2);
        return Math.max(0, 1000 - attemptPenalty - hintPenalty - timePenalty);
    }

    /**
     * Returns a star rating (1-3) based on the score.
     *
     * @return 1, 2, or 3 stars
     */
    public int starRating() {
        int score = computeScore();
        if (score >= 800) return 3;
        if (score >= 500) return 2;
        return 1;
    }

    // -------------------------------------------------------------------------
    // Accessors
    // -------------------------------------------------------------------------

    public String    getTitle()          { return title; }
    public Difficulty getDifficulty()    { return difficulty; }
    public int[]     getSecret()         { return secret.clone(); }
    public List<Clue> getClues()         { return clues; }
    public int       getCodeLength()     { return secret.length; }
    public int       getMaxAttempts()    { return maxAttempts; }
    public int       getAttemptsUsed()   { return attemptsUsed; }
    public int       getAttemptsLeft()   { return maxAttempts - attemptsUsed; }
    public int       getHintsUsed()      { return hintsUsed; }
    public int       getHintsLeft()      { return MAX_HINTS - hintsUsed; }
    public boolean   isSolved()          { return solved; }
    public boolean   isLockedOut()       { return lockedOut; }
    public boolean   isGameOver()        { return solved || lockedOut; }
    public long      getElapsedMs()      { return elapsedMs > 0 ? elapsedMs
                                               : (startTimeMs > 0
                                                  ? System.currentTimeMillis() - startTimeMs
                                                  : 0); }

    /**
     * Resets the model to its initial state so the same puzzle can be retried.
     */
    public void reset() {
        attemptsUsed = 0;
        hintsUsed    = 0;
        solved       = false;
        lockedOut    = false;
        startTimeMs  = 0;
        elapsedMs    = 0;
    }
}
