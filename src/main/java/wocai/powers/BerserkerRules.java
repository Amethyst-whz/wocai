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

    public static float damage(float damage, int level) {
        // Add percentage points. Leave rounding to the game after other modifiers.
        return damage * (100 + bonus(level)) / 100f;
    }

    public static float openingDamage(float damage, int level, boolean weak) {
        if (weak && !immuneWeak(level) && immuneWeak(level + 1)) damage /= 0.75f;
        return damage(damage, level + 1);
    }
}
