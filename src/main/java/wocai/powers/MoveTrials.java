package wocai.powers;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/** setMove appends to history even when an enemy has not acted yet. */
final class MoveTrials {
    private MoveTrials() { }

    static boolean find(List<Byte> history, byte scheduled, BooleanSupplier roll) {
        List<Byte> original = new ArrayList<>(history);
        int size = original.size();
        int previous = size > 0 && original.get(size - 1) == scheduled ? size - 1 : size;
        for (int i = 0; i < 8; i++) {
            history.clear();
            history.addAll(original.subList(0, previous));
            if (roll.getAsBoolean()) return true;
        }
        history.clear();
        history.addAll(original);
        return false;
    }
}
