import safe.solver.ClueSolver;
import safe.model.EvalResult;
public class Fix {
    public static void main(String[] a) {
        int[] s = {3,1,7};
        // Clue that distinguishes 310 from 317: need different results for these two
        // Try sample 317: trivially gives 3,0 for 317 and 1,1 for 310 - but thats the secret itself
        // Try sample 710: vs 317: placed=0(7!=3,1!=1-wait 1==1 yes placed=1), mis: 7 in {3,7}->yes, 0 in {3} no -> placed=1,mis=1
        //                  vs 310: placed=0(7!=3,1==1,0==0)-> placed=2, mis: 7 in {3} no -> placed=2,mis=0
        // So 710: gives (1,1) for 317 and (2,0) for 310 -> distinguishes!
        int[] sample = {7,1,0};
        EvalResult r317 = ClueSolver.evaluate(new int[]{3,1,7}, sample);
        EvalResult r310 = ClueSolver.evaluate(new int[]{3,1,0}, sample);
        System.out.println("710 vs 317: placed="+r317.wellPlaced+" mis="+r317.misplaced);
        System.out.println("710 vs 310: placed="+r310.wellPlaced+" mis="+r310.misplaced);
        // Try 217
        int[] s2 = {2,1,7};
        EvalResult a317 = ClueSolver.evaluate(new int[]{3,1,7}, s2);
        EvalResult a310 = ClueSolver.evaluate(new int[]{3,1,0}, s2);
        System.out.println("217 vs 317: placed="+a317.wellPlaced+" mis="+a317.misplaced);
        System.out.println("217 vs 310: placed="+a310.wellPlaced+" mis="+a310.misplaced);
        // Try 507
        int[] s3 = {5,0,7};
        EvalResult b317 = ClueSolver.evaluate(new int[]{3,1,7}, s3);
        EvalResult b310 = ClueSolver.evaluate(new int[]{3,1,0}, s3);
        System.out.println("507 vs 317: placed="+b317.wellPlaced+" mis="+b317.misplaced);
        System.out.println("507 vs 310: placed="+b310.wellPlaced+" mis="+b310.misplaced);
    }
}