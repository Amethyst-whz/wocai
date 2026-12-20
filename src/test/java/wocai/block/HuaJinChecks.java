package wocai.block;

/** Standalone checks without a game window. See README for the command. */
public final class HuaJinChecks {
    private static void check(boolean result, String label) {
        if (!result) throw new AssertionError(label);
    }

    private static void hits(int marked, int damage, int hits, int successes) {
        HuaJinCounter counter = new HuaJinCounter();
        counter.armDraw();
        counter.gain(marked);
        int rewards = 0;
        for (int i = 0; i < hits; i++) {
            counter.beginHit(damage);
            counter.spend(damage);
            if (counter.finishHit()) rewards++;
        }
        check(counter.remaining() == Math.max(0, marked - damage * hits), "status amount");
        check(counter.current() == successes, "wrong count for " + damage + " x " + hits);
        check(rewards == Math.min(1, successes), "draw cap");
        check(counter.nextTurn() == Math.min(marked, damage * hits), "convert only marked absorption");
        check(counter.current() == 0 && counter.nextTurn() == 0, "no carry");
    }

    private static int retreatHit(HuaJinCounter counter, int damage) {
        int before = counter.current();
        counter.beginHit(damage);
        counter.spend(damage);
        counter.finishHit();
        int refill = counter.retreatBonus(before);
        counter.gain(refill);
        return refill;
    }

    private static void retreats() {
        for (int initial : new int[]{11, 14}) {
            HuaJinCounter counter = new HuaJinCounter();
            counter.gain(initial);
            counter.armRetreat();
            for (int i = 0; i < 5; i++) retreatHit(counter, 5);
            check(counter.remaining() == (initial == 11 ? 0 : 4), "retreat remainder");
            check(counter.nextTurn() == (initial == 11 ? 23 : 25), "actual absorption only");
            check(counter.retreatsLeft() == 0, "retreat expires");
        }
        HuaJinCounter counter = new HuaJinCounter();
        counter.gain(3);
        counter.armRetreat();
        for (int i = 0; i < 5; i++) {
            counter.armRetreat();
            check(retreatHit(counter, 3) == 3 && counter.remaining() == 3, "exact depletion");
        }
        counter.armRetreat();
        check(retreatHit(counter, 3) == 0 && counter.nextTurn() == 18, "five shared refills");
        counter.gain(11);
        counter.armRetreat();
        check(retreatHit(counter, 25) == 0 && counter.retreatsLeft() == 5, "partial deflection");
        check(counter.nextTurn() == 11, "large hit");
        counter.armRetreat();
        counter.gain(5);
        counter.stopRetreat();
        check(retreatHit(counter, 5) == 0, "berserker stops refills");
    }

    public static void main(String[] args) {
        retreats();
        hits(29, 30, 1, 0);
        hits(30, 30, 1, 1);
        hits(16, 30, 1, 0);
        hits(16, 10, 3, 1);
        hits(40, 60, 1, 0);
        hits(25, 10, 3, 2);
        hits(6, 8, 1, 0); // ordinary block may cover the rest, but does not count
        hits(6, 6, 1, 1);
        hits(6, 3, 2, 2);
        hits(6, 4, 2, 1);
        hits(6, 5, 1, 1);
        HuaJinCounter refill = new HuaJinCounter();
        for (int i = 0; i < 2; i++) {
            refill.armDraw();
            refill.gain(6);
            refill.beginHit(6);
            refill.spend(6);
            check(refill.finishHit() == (i == 0), "depletion must not rearm draw");
            check(refill.remaining() == 0, "no empty shield");
        }
        check(refill.nextTurn() == 12, "depleted shield retained both successes");
        hits(12, 10, 1, 1);
        hits(12, 6, 2, 2);
        hits(12, 7, 2, 1);
        hits(12, 15, 1, 0);
        int[] areaBonus = {0, 1, 1, 2, 2, 3, 4, 4, 5, 5, 6, 7, 7, 8, 8, 9};
        for (int n = 0; n <= 60; ++n) {
            check(HuaJinCounter.payment(n, Integer.MAX_VALUE) == n, "retained counter spends all");
            for (boolean upgraded : new boolean[]{false, true}) {
                int single = HuaJinCounter.payment(n, upgraded ? 8 : 6);
                check(HuaJinCounter.borrowedGuard(single) == Math.min(n / 2, upgraded ? 4 : 3),
                        "only paid points grant Hua Jin");
                int area = HuaJinCounter.payment(n, upgraded ? 15 : 10);
                check(HuaJinCounter.areaBonus(area) == areaBonus[Math.min(n, upgraded ? 15 : 10)],
                        "area bonus " + n);
                int paid = HuaJinCounter.payment(n, upgraded ? 12 : 9);
                int sum = 0;
                for (int i = 0; i < 3; i++) sum += HuaJinCounter.punchBonus(paid, i, 3);
                check(sum == Math.min(n, upgraded ? 12 : 9), "punches share one payment");
                check(HuaJinCounter.punchDraw(paid) == Math.min(n / 4, upgraded ? 3 : 2),
                        "draw once per four points");
            }
        }
        check(HuaJinCounter.punchBonus(4, 0, 3) == 2 && HuaJinCounter.punchBonus(4, 1, 3) == 1
                && HuaJinCounter.punchBonus(4, 2, 3) == 1, "4 points split 2/1/1");
        int left = 10 - HuaJinCounter.payment(10, 6);
        check(left == 4 && 3 + HuaJinCounter.areaBonus(left) == 5, "single before area");
        check(left - HuaJinCounter.payment(left, 10) == 0, "use remainder");
        int first = HuaJinCounter.payment(12, 8);
        check(HuaJinCounter.borrowedGuard(first) == 4 && HuaJinCounter.punchDraw(12 - first) == 1,
                "Borrow Force first");
        check(HuaJinCounter.punchDraw(12) == 3 && HuaJinCounter.borrowedGuard(0) == 0,
                "Farmers Fists first");
        check(HuaJinCounter.payment(6, 6) == 6, "exact payment");
        check(HuaJinCounter.payment(12, 10) == 10, "remainder");
        HuaJinCounter retained = new HuaJinCounter();
        retained.gain(12);
        retained.beginHit(10);
        retained.spend(10);
        check(!retained.finishHit() && retained.nextTurn() == 10, "non-starter earns without draw");
        check(retained.remaining() == 2 && retained.turnStartLoss(7, 7) == 5, "ordinary only");
        check(retained.turnStartLoss(30, 15) == 15, "Calipers");
        check(retained.turnStartLoss(2, 15) == 0, "all Hua Jin");
        hits(9, 4, 3, 2);
        hits(12, 2, 7, 6);
        hits(0, 4, 2, 0);
        hits(9, 0, 1, 0);
        HuaJinCounter c = new HuaJinCounter();
        c.gain(6);
        c.gain(3);
        c.spend(2);
        check(c.remaining() == 7 && c.current() == 0, "loss outside a hit");
        c.beginHit(0);
        c.spend(2);
        check(!c.finishHit() && c.remaining() == 5 && c.current() == 0, "non-attack damage");
        c.spend(999);
        check(c.remaining() == 0, "turn start loss");
        c.armDraw();
        check(!c.resolveHit(0, 3), "non-attack");
        check(!c.resolveHit(9, 6), "partial block");
        check(c.current() == 0 && c.earned() == 6, "only enemy absorption builds points");
        check(c.resolveHit(2, 2), "first full block");
        check(c.earned() == 8, "full and partial absorption combine");
        c.armDraw();
        check(!c.resolveHit(2, 2) && c.current() == 2, "duplicate starter");
        c.nextTurn();
        check(!c.resolveHit(1, 1) && c.current() == 1, "unarmed success");
        c.nextTurn();
        c.armDraw();
        check(c.resolveHit(3, 3), "reward available again");
        check(DeflectionRules.intentBonus(-1) == 0, "no attack");
        check(10 + DeflectionRules.intentBonus(30) == 25, "thirty");
        check(14 + DeflectionRules.intentBonus(61) == 44, "odd hit rounds down");
        check(10 + DeflectionRules.intentBonus(10) == 15, "single hit, not total");
        check(4 + DeflectionRules.interceptBonus(false) == 4, "intercept idle");
        check(4 + DeflectionRules.interceptBonus(true) == 8, "intercept attacking");
        DeflectionRules.Momentum momentum = new DeflectionRules.Momentum();
        check(momentum.spend(4) == 0 && momentum.progress() == 4, "partial progress");
        check(momentum.spend(0) == 0 && momentum.progress() == 4, "no reward for expiring points");
        check(momentum.spend(6) == 2 && momentum.progress() == 0, "across payments");
        check(momentum.spend(9) == 1 && momentum.spend(10) == 2 && momentum.progress() == 4,
                "multiple thresholds and remainder");
        HuaJinCounter loss = new HuaJinCounter();
        loss.recordAttackLoss(3);
        loss.recordAttackLoss(4);
        check(loss.previousLoss() == 0, "no early loss credit");
        check(loss.nextTurn() == 0 && loss.previousLoss() == 7, "unblocked hits do not mint Fa Jin");
        check(loss.nextTurn() == 0 && loss.previousLoss() == 0, "only the last enemy turn");
        loss.resolveHit(10, 3);
        loss.recordAttackLoss(7);
        check(loss.nextTurn() == 3 && loss.previousLoss() == 7, "keep both amounts separate");
        for (int points = 0; points <= 10; points++) {
            check(HuaJinCounter.punchBonus(points, 0, 2) == (points + 1) / 2
                    && HuaJinCounter.punchBonus(points, 1, 2) == points / 2, "two-punch split");
        }
        System.out.println("HuaJin checks passed");
    }
}
