package wocai.cards;

/** Shared across turns and all copies. FlyingDance.Reset replaces this at combat start. */
public final class DanceHits {
    private int hits;

    boolean record(boolean playerSource, int hpLost) {
        if (!playerSource || hpLost <= 0) return false;
        hits++;
        return true;
    }

    int bonus(int perHit) {
        return hits * perHit;
    }
}
