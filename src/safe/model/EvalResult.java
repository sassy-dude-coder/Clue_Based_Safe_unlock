package safe.model;

/**
 * Immutable value type returned by {@link safe.solver.ClueSolver#evaluate}.
 */
public final class EvalResult {

    /** Digits correct and in the right position. */
    public final int wellPlaced;

    /** Digits correct but in the wrong position. */
    public final int misplaced;

    public EvalResult(int wellPlaced, int misplaced) {
        this.wellPlaced = wellPlaced;
        this.misplaced  = misplaced;
    }

    @Override
    public String toString() {
        return "EvalResult{wellPlaced=" + wellPlaced + ", misplaced=" + misplaced + "}";
    }
}
