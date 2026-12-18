package wocai.powers;

import java.util.ArrayDeque;
import java.util.Deque;

/** Each played copy protects one hit, in play order. */
final class BulletCharges {
    private final Deque<Integer> shots = new ArrayDeque<>();

    void add(int damage) { shots.addLast(damage); }
    int size() { return shots.size(); }
    int next() { return shots.isEmpty() ? 0 : shots.getFirst(); }

    int fire(int hp, int incoming) {
        if (hp <= 0 || incoming < hp || shots.isEmpty()) return 0;
        return shots.removeFirst();
    }
}
