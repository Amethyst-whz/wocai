package wocai.powers;

/** Values shared by previews, combat callbacks and the offline checks. */
public final class BerserkerRules {
    private BerserkerRules() {}

    public static long bonus(int level) { return 20L * Math.max(0, level); }
    public static int cost(int level) { return Math.min(5, Math.max(0, level)); }
    public static boolean immuneFrail(int level) { return level >= 2; }
    public static boolean immuneWeak(int level) { return level >= 3; }
    public static boolean canDeflect(int level) { return level < 2; }
    public static boolean canRelease(int level) { return level < 1; }

    public static int shieldBonus(int level, int lastKillMaxHp) {
        return level > 0 ? lastKillMaxHp / 5 : 0;
    }

    public static boolean desperate(int level, int hp, int maxHp) {
        return level > 0 && hp <= maxHp / 2;
    }

    public static int missingHealthCost(int level, int paid, int limit) {
        return level > 0 ? (Math.max(0, limit - paid) + 2) / 3 : 0;
    }

    public static final class Hits {
        private int progress;
        public int progress() { return progress; }

        public boolean record(int level) {
            progress += level >= 3 ? 2 : 1;
            if (progress < 10) return false;
            progress -= 10;
            return true;
        }
    }

    public static float damage(float damage, int level) {
        // Add percentage points. Leave rounding to the game after other modifiers.
        return damage * (100 + bonus(level)) / 100f;
    }

    public static float openingDamage(float damage, int level, boolean weak) {
        if (weak && !immuneWeak(level) && immuneWeak(level + 1)) damage /= 0.75f;
        return damage(damage, level + 1);
    }
}
