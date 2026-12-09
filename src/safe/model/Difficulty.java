package safe.model;

/**
 * Puzzle difficulty level.
 */
public enum Difficulty {
    EASY("Easy", 3),
    MEDIUM("Medium", 4),
    HARD("Hard", 5);

    private final String label;
    private final int    codeLength;

    Difficulty(String label, int codeLength) {
        this.label      = label;
        this.codeLength = codeLength;
    }

    public String getLabel()     { return label; }
    public int    getCodeLength(){ return codeLength; }
}
