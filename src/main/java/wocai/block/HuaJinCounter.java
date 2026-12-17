package wocai.block;

/** One counter per combat. A full hit and the starter card's draw reward are separate. */
public final class HuaJinCounter {
    private int successes;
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
