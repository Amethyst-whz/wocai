package wocai.block;

/** One counter per combat. A full hit and the starter card's draw reward are separate. */
public final class HuaJinCounter {
    private int marked;
    private int beforeHit;
    private int incoming;
    private int successes;
    private int earned;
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

    public int nextTurn() {
        int points = earned;
        earned = 0;
        successes = 0;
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

    /** Cycle extra points through the three punches, left-right-left. */
    public static int punchBonus(int bonus, int index) {
        return bonus / 3 + (index < bonus % 3 ? 1 : 0);
    }
}
