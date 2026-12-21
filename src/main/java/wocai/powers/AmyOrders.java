package wocai.powers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Each order tracks only events after its issue. No order restricts the next card. */
public final class AmyOrders {
    public enum Kind {
        SKILLS("PentosStrike"), HITS("AllOutFire"), DEFEND("DontYouDie"),
        YELIN("EasyToFool"), MIX("LeftAndRight"), TEAM("CommanderAmy");

        final String card;
        Kind(String card) { this.card = "wocai:" + card; }
    }

    public static final class Order {
        public final Kind kind;
        public final int reward;
        private int progress;
        private String firstCharacter;

        private Order(Kind kind, int reward) {
            this.kind = kind;
            this.reward = reward;
        }

        public int progress() { return progress; }

        private boolean play(boolean attack, boolean skill, boolean yeLin, String character) {
            switch (kind) {
                case SKILLS: return skill && ++progress == 2;
                case YELIN: return yeLin;
                case MIX:
                    if (attack) progress |= 1;
                    if (skill) progress |= 2;
                    return progress == 3;
                case TEAM:
                    if (character == null) return false;
                    if (firstCharacter == null) firstCharacter = character;
                    progress = 1;
                    return !firstCharacter.equals(character);
                default: return false;
            }
        }
    }

    private final List<Order> pending = new ArrayList<>();
    private boolean completed;
    public List<Order> pending() { return Collections.unmodifiableList(pending); }
    public boolean completed() { return completed; }
    public void issue(Kind kind, int reward) { pending.add(new Order(kind, reward)); }

    private List<Order> collect(java.util.function.Predicate<Order> test) {
        List<Order> done = new ArrayList<>();
        java.util.Iterator<Order> it = pending.iterator();
        while (it.hasNext()) {
            Order order = it.next();
            if (test.test(order)) {
                done.add(order);
                it.remove();
                completed = true;
            }
        }
        return done;
    }

    public List<Order> play(boolean automatic, boolean attack, boolean skill, boolean yeLin, String character) {
        if (automatic) return Collections.emptyList();
        return collect(o -> o.play(attack, skill, yeLin, character));
    }

    public List<Order> hit() {
        return collect(o -> o.kind == Kind.HITS && ++o.progress == 3);
    }

    public List<Order> assist(Order chosen) { return collect(o -> o == chosen); }

    public List<Order> finish(int block) {
        // Take one snapshot before paying any of the end-of-turn rewards.
        List<Order> done = collect(o -> o.kind == Kind.DEFEND && block >= 20);
        pending.clear();
        completed = false;
        return done;
    }
}
