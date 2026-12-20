package wocai.block;

/** One counter per combat. A full hit and the starter card's draw reward are separate. */
public final class HuaJinCounter {
    private int marked;
    private int beforeHit;
    private int incoming;
    private int successes;
    private boolean retreatActive;
    private int retreatUses;

    public void armRetreat() { retreatActive = true; }
    public void stopRetreat() { retreatActive = false; }
    public int retreatsLeft() { return retreatActive ? 5 - retreatUses : 0; }

    // Called once after resolving a hit, never during ordinary block loss.
    public int retreatBonus(int successesBeforeHit) {
        if (successes <= successesBeforeHit || retreatsLeft() == 0) return 0;
        retreatUses++;
        return 3;
    }

    private int earned;
    // HP actually lost is a one-turn fallback, never part of the spendable Fa Jin pool.
    private int pendingLoss;
    private int previousLoss;
    boolean clearingOrdinary;

    public int remaining() { return marked; }
    public void gain(int gained) { marked += Math.max(0, gained); }
    public void spend(int lost) { marked = Math.max(0, marked - Math.max(0, lost)); }

    public void beginHit(int damage) {
        incoming = damage;
        beforeHit = marked;
    }

    public boolean finishHit() {
        int hit = incoming;
        incoming = 0;
        return resolveHit(hit, beforeHit - marked);
    }

    private boolean drawArmed;

    public void armDraw() {
        drawArmed = successes == 0;
    }

    public boolean resolveHit(int incoming, int absorbed) {
        if (incoming <= 0 || absorbed <= 0) return false;
        // Partial absorption earns points, but does not use up the first full deflection.
        earned += Math.min(incoming, absorbed);
        if (absorbed < incoming) return false;
        successes++;
        boolean reward = drawArmed;
        drawArmed = false;
        return reward;
    }

    public void recordAttackLoss(int lost) {
        if (lost > 0) pendingLoss += lost;
    }

    public int previousLoss() { return previousLoss; }

    public int nextTurn() {
        previousLoss = pendingLoss;
        pendingLoss = 0;
        int points = earned;
        earned = 0;
        successes = 0;
        retreatActive = false;
        retreatUses = 0;
        drawArmed = false;
        return points;
    }

    public int current() { return successes; }
    public int earned() { return earned; }

    public int turnStartLoss(int totalBlock, int requested) {
        return Math.min(requested, Math.max(0, totalBlock - marked));
    }

    public static int payment(int balance, int limit) {
        return Math.max(0, Math.min(balance, limit));
    }

    /** Each reward uses the points actually spent on this card, without carry. */
    public static int borrowedGuard(int paid) { return paid / 2; }
    public static int punchDraw(int paid) { return paid / 4; }

    /** Round once before applying Strength and per-target modifiers. */
    public static int areaBonus(int paid) { return Math.round(0.6f * paid); }

    /** Cycle extra points from the first punch, giving earlier hits the remainder. */
    public static int punchBonus(int bonus, int index, int count) {
        return bonus / count + (index < bonus % count ? 1 : 0);
    }
}
