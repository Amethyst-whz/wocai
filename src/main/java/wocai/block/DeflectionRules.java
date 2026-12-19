package wocai.block;

/** Values used in target previews, combat and offline checks. */
public final class DeflectionRules {
    private DeflectionRules() {}

    public static int intentBonus(int singleHit) {
        return Math.max(0, singleHit) / 2;
    }

    public static int interceptBonus(boolean attacking) {
        return attacking ? 4 : 0;
    }

    /** Progress belongs to the power, not to the expiring Fa Jin balance. */
    public static final class Momentum {
        private int remainder;

        public int spend(int paid) {
            int total = remainder + Math.max(0, paid);
            remainder = total % 5;
            return total / 5;
        }

        public int progress() { return remainder; }
    }
}
