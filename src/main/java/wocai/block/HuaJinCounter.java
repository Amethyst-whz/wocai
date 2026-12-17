package wocai.block;

/** One counter per combat. A full hit and the starter card's draw reward are separate. */
public final class HuaJinCounter {
    private int marked;
    private int beforeHit;
    private int incoming;
    private int successes;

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
    private int previous;
    private boolean drawArmed;

    public void armDraw() {
        drawArmed = successes == 0;
    }

    public boolean resolveHit(int incoming, int absorbed) {
        if (incoming <= 0 || absorbed != incoming) return false;
        successes++;
        boolean reward = drawArmed;
        drawArmed = false;
        return reward;
    }

    public void nextTurn() {
        previous = successes;
        successes = 0;
        drawArmed = false;
    }

    public int current() { return successes; }
    public int previous() { return previous; }
}
