package wocai.potions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The shop is generated on room entry. Returning to that floor must recreate its stock. */
public final class AngelRules {
    static final int PRICE = 100;
    static final int ENERGY = 3;
    static boolean offer(int act, int floor, int firstShop, boolean yelin) {
        return yelin && act == 3 && (firstShop < 0 || firstShop == floor);
    }

    // Turn end, lethal damage to the last monster, and escape can converge in the same frame.
    public static final class Obligation {
        private boolean due;
        private boolean fatal;
        boolean pending() { return due; }
        boolean begin() {
            if (due || fatal) return false;
            due = true;
            return true;
        }
        boolean settle(java.util.function.BooleanSupplier pay) {
            if (due) {
                due = false;
                fatal = !pay.getAsBoolean();
            }
            return !fatal;
        }
    }

    enum Partner { QIN, SHA, AMY }

    /** Preview and payment use the same stable ordering, including duplicates. */
    static final class Price<T> {
        private final List<T> picks = new ArrayList<>(Collections.nCopies(3, null));
        private final int[] counts = new int[3];
        private final int[] priorities = new int[3];

        void consider(Partner who, T card, boolean rare, boolean upgraded, boolean bottled) {
            if (who == null || !rare) return;
            int i = who.ordinal();
            int priority = (bottled ? 2 : 0) + (upgraded ? 1 : 0);
            if (counts[i]++ == 0 || priority < priorities[i]) {
                picks.set(i, card);
                priorities[i] = priority;
            }
        }

        int count(Partner who) { return counts[who.ordinal()]; }
        boolean complete() { return !picks.contains(null); }
        List<T> payment() { return complete() ? new ArrayList<>(picks) : Collections.emptyList(); }
    }
}
