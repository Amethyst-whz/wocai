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
        counter.nextTurn();
        check(counter.current() == 0 && counter.previous() == successes, "rollover");
        counter.nextTurn();
        check(counter.previous() == 0, "stale previous turn");
    }

    public static void main(String[] args) {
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
        refill.nextTurn();
        check(refill.previous() == 2, "depleted shield retained both successes");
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
        check(c.resolveHit(2, 2), "first full block");
        c.armDraw();
        check(!c.resolveHit(2, 2) && c.current() == 2, "duplicate starter");
        c.nextTurn();
        check(!c.resolveHit(1, 1) && c.current() == 1, "unarmed success");
        c.nextTurn();
        c.armDraw();
        check(c.resolveHit(3, 3), "reward available again");
        System.out.println("HuaJin checks passed");
    }
}
