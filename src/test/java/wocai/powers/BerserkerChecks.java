package wocai.powers;

import static wocai.powers.BerserkerRules.*;

public class BerserkerChecks {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        int[] expected = {0,20,35,50,75,100,110,120,120};
        int[] strike = {6,7,8,9,10,12,12,13,13};
        for (int n = 0; n < expected.length; n++) {
            check(bonus(n) == expected[n], "bonus " + n);
            check((int) damage(6, n) == strike[n], "strike " + n);
            check(immuneFrail(n) == (n >= 2), "frail " + n);
            check(immuneWeak(n) == (n >= 3), "weak " + n);
            check(canDeflect(n) == (n < 3), "deflect " + n);
            check(canRelease(n, false) == (n < 2), "normal fa jin " + n);
            check(canRelease(n, true) == (n < 3), "special fa jin " + n);
            check(cost(n) == Math.min(5, Math.max(0, n - 2)), "max HP " + n);
            // One rounding per hit. Check the opening attack with strength and enemy Vulnerable.
            for (int base : new int[]{6,9,12,17}) {
                float input = base * 1.5f;
                check((int) openingDamage(input,n,false) == (int) damage(input,n+1), "opening " + n);
                if (n < 3) {
                    int weakHit = (int) openingDamage(input * 0.75f,n,true);
                    check(weakHit == (int) damage(n == 2 ? input : input * 0.75f,n+1), "cleanse " + n);
                }
            }
        }
        check(cost(99)==5 && cap(99)==7, "cap");
        check((int)damage(3,2)*3==12, "per-hit rounding");
        check((int)damage((14+3)*1.5f,5)==51, "multipliers");
        System.out.println("Berserker checks passed");
    }
}
