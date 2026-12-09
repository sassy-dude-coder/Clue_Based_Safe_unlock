import safe.solver.ClueSolver;
import safe.model.Clue;
import java.util.*;
public class Diagnose {
    static void check(String name, int[] secret, List<Clue> clues) {
        List<int[]> sols = ClueSolver.findAllSolutions(secret.length, clues);
        System.out.print(name + " (" + sols.size() + " sols): ");
        int max = Math.min(sols.size(), 6);
        for(int i=0;i<max;i++){for(int d:sols.get(i))System.out.print(d);System.out.print(" ");}
        System.out.println();
    }
    public static void main(String[] a) {
        check("E2 317", new int[]{3,1,7}, List.of(
            new Clue(new int[]{1,3,5}, 0, 2),new Clue(new int[]{3,5,6}, 1, 0),
            new Clue(new int[]{0,7,1}, 0, 2),new Clue(new int[]{9,4,8}, 0, 0)));
        check("E3 805", new int[]{8,0,5}, List.of(
            new Clue(new int[]{8,6,2}, 1, 0),new Clue(new int[]{0,5,8}, 0, 3),
            new Clue(new int[]{9,1,3}, 0, 0),new Clue(new int[]{4,0,1}, 1, 0)));
        check("M1 2841", new int[]{2,8,4,1}, List.of(
            new Clue(new int[]{5,6,1,7}, 0, 1),new Clue(new int[]{2,3,0,9}, 1, 0),
            new Clue(new int[]{8,2,4,6}, 1, 2),new Clue(new int[]{1,8,7,4}, 1, 2),
            new Clue(new int[]{6,5,3,1}, 1, 0)));
        check("M2 6390", new int[]{6,3,9,0}, List.of(
            new Clue(new int[]{6,0,4,5}, 1, 1),new Clue(new int[]{3,9,6,0}, 1, 3),
            new Clue(new int[]{1,2,9,7}, 1, 0),new Clue(new int[]{5,3,1,0}, 2, 0)));
        check("M3 5072", new int[]{5,0,7,2}, List.of(
            new Clue(new int[]{5,3,1,8}, 1, 0),new Clue(new int[]{0,7,2,5}, 0, 4),
            new Clue(new int[]{4,0,9,3}, 1, 0),new Clue(new int[]{5,0,2,7}, 2, 2)));
        check("H2 70493", new int[]{7,0,4,9,3}, List.of(
            new Clue(new int[]{7,2,4,5,1}, 2, 0),new Clue(new int[]{0,7,9,4,3}, 1, 4),
            new Clue(new int[]{1,0,6,9,3}, 3, 0),new Clue(new int[]{7,5,4,9,8}, 3, 0),
            new Clue(new int[]{2,0,4,3,9}, 2, 2)));
    }
}