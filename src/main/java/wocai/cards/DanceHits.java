package wocai.cards;

/** Shared this turn, even while the card is outside the hand. */
public final class DanceHits {
    private int turn = -1;
    private int hits;

    boolean record(int currentTurn, boolean playerSource, int hpLost) {
        if (!playerSource || hpLost <= 0) return false;
        if (currentTurn != turn) {
            turn = currentTurn;
            hits = 0;
        }
        hits++;
        return true;
    }

    int bonus(int currentTurn, int perHit) {
        return turn == currentTurn ? hits * perHit : 0;
    }
}
