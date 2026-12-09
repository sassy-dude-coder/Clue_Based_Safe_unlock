package safe.model;

/**
 * Represents a single clue in the puzzle.
 * <p>
 * A clue pairs a sample code (array of digits) with the feedback produced when
 * that sample is compared against the secret code:
 * <ul>
 *   <li>{@code correctPlaced}   – digits that are the right value <em>and</em> in the right position.</li>
 *   <li>{@code correctMisplaced} – digits that are the right value but in the wrong position.</li>
 * </ul>
 * Repeated-digit handling follows the standard Mastermind rule: each digit in
 * the secret can only account for one match (placed takes priority).
 */
public final class Clue {

    /** Sample digits shown to the player. */
    private final int[] sampleDigits;

    /** Number of digits correct and well-placed (green). */
    private final int correctPlaced;

    /** Number of digits correct but wrongly placed (amber). */
    private final int correctMisplaced;

    /**
     * Constructs a Clue.
     *
     * @param sampleDigits    the sample code digits (not modified, a copy is stored)
     * @param correctPlaced   count of well-placed correct digits
     * @param correctMisplaced count of misplaced correct digits
     */
    public Clue(int[] sampleDigits, int correctPlaced, int correctMisplaced) {
        this.sampleDigits      = sampleDigits.clone();
        this.correctPlaced     = correctPlaced;
        this.correctMisplaced  = correctMisplaced;
    }

    /** @return a defensive copy of the sample digits */
    public int[] getSampleDigits() {
        return sampleDigits.clone();
    }

    /** @return number of digits correct and well-placed */
    public int getCorrectPlaced() {
        return correctPlaced;
    }

    /** @return number of digits correct but wrongly placed */
    public int getCorrectMisplaced() {
        return correctMisplaced;
    }

    /**
     * Builds a human-readable label for this clue, e.g. "682".
     *
     * @return the sample digits as a string
     */
    public String getSampleString() {
        StringBuilder sb = new StringBuilder();
        for (int d : sampleDigits) sb.append(d);
        return sb.toString();
    }

    @Override
    public String toString() {
        return getSampleString()
                + " → placed=" + correctPlaced
                + " misplaced=" + correctMisplaced;
    }
}
