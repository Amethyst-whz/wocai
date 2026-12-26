package wocai.powers;

import static wocai.powers.BerserkerRules.*;

public class BerserkerChecks {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        check(!AttackHistory.openingPair(0, false), "no energy on first attack");
        check(AttackHistory.openingPair(1, true), "first two attacks adjacent");
        check(!AttackHistory.openingPair(1, false) && !AttackHistory.openingPair(2, true),
                "a broken pair cannot be repaired, and a third attack cannot pay again");
        check(canStart(false, 0) && !canStart(false, 1) && !canStart(true, 0), "only first card, once");
        check(!belowHalf(36,72) && belowHalf(35,72), "strict threshold");
        check(belowHalf(36,73) && !belowHalf(37,73), "odd max health");
        check((int)damage(6,72,72) == 8 && (int)damage(6,35,72) == 10, "strike");
        check((int)damage(7 + 7 + 1,35,72) * 2 == 50, "solo counter");
        check((int)damage(9 + 7 + 1 + 6,35,72) * 2 == 78, "Amy counter");
        check((int)damage(9 * 0.75f,36,72) == 9, "retain fractional weak before rounding");
        check(shieldBonus(49) == 9 && shieldBonus(0) == 0, "last kill");
        for (int paid = 0; paid <= 12; paid++) {
            check(missingHealthCost(false, paid, 12) == 0, "normal stance");
            check(missingHealthCost(true, paid, 12) == (int)Math.ceil((12-paid)/3.0), "force release");
        }
        Hits hits = new Hits();
        for (int i=0; i<9; i++) check(!hits.recordHit(), "no early proc");
        check(hits.afterAttackLoss() && hits.progress()==1, "bonus crosses ten, keeps excess");
        for (int i=0; i<8; i++) check(!hits.recordHit(), "second cycle");
        check(hits.recordHit() && hits.progress()==0, "ten hits");
        System.out.println("Berserker checks passed");
    }
}
