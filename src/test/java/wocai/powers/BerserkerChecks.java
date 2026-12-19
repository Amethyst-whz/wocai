package wocai.powers;

import static wocai.powers.BerserkerRules.*;

public class BerserkerChecks {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        int[] strike = {6, 7, 8, 9, 10, 12, 13, 14, 15, 16, 18};
        for (int n = 0; n < strike.length; n++) {
            check(bonus(n) == n * 20, "bonus " + n);
            check((int) damage(6, n) == strike[n], "strike " + n);
            check(immuneFrail(n) == (n >= 2), "frail " + n);
            check(immuneWeak(n) == (n >= 3), "weak " + n);
            check(canDeflect(n) == (n < 2), "deflect " + n);
            check(canRelease(n) == (n == 0), "fa jin " + n);
            check(cost(n) == Math.min(5, n), "max HP " + n);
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
        check(cost(99)==5 && bonus(99)==1980, "only HP loss is capped");
        check((int)damage(3,2)*3==12, "per-hit rounding");
        check((int)damage((14+3)*1.5f,5)==51, "multipliers");
        check(shieldBonus(0, 99) == 0 && shieldBonus(3, 0) == 0, "shield needs a mode and a kill");
        check(shieldBonus(1, 99) == 19 && shieldBonus(4, 36) == 7, "last maximum rounds down");
        check(!desperate(0, 1, 75) && desperate(1, 37, 75) && !desperate(1, 38, 75)
                && desperate(3, 36, 72), "half health including odd maximum");
        for (int paid = 0; paid <= 12; paid++) {
            check(missingHealthCost(0, paid, 12) == 0, "ordinary release");
            check(missingHealthCost(1, paid, 12) == 4 - paid / 3, "forced release " + paid);
        }
        Hits hits = new Hits();
        for (int i = 1; i <= 9; i++) check(!hits.record(2), "early hit " + i);
        check(hits.record(3) && hits.progress() == 1, "carry across ten");
        for (int i = 1; i <= 4; i++) check(!hits.record(3), "double hit " + i);
        check(hits.record(0) && hits.progress() == 0, "regular after doubled hits");
        check((int)damage(5, 3) * 4 == 32 && (int)damage(32, 3) == 51, "third layer");
        System.out.println("Berserker checks passed");
    }
}
