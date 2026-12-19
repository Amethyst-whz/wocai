package wocai.powers;

/** Values shared by previews, combat callbacks and the offline checks. */
public final class BerserkerRules {
    private static final int[] BONUS = {0, 20, 35, 50, 75, 100, 110, 120};
    public static final int MAX = BONUS.length - 1;

    private BerserkerRules() {}

    public static int cap(int level) { return Math.min(MAX, Math.max(0, level)); }
    public static int bonus(int level) { return BONUS[cap(level)]; }
    public static int cost(int level) { return Math.max(0, cap(level) - 2); }
    public static boolean immuneFrail(int level) { return level >= 2; }
    public static boolean immuneWeak(int level) { return level >= 3; }
    public static boolean canDeflect(int level) { return level < 3; }

    public static boolean canRelease(int level, boolean special) {
        return level < 2 || (special && level == 2);
    }

    public static float damage(float damage, int level) {
        // Leave the final rounding to the game, after all damage modifiers.
        return damage * (100 + bonus(level)) / 100f;
    }

    public static float openingDamage(float damage, int level, boolean weak) {
        // Vanilla Weak has already reduced the preview before the 2 -> 3 transition.
        if (weak && !immuneWeak(level) && immuneWeak(level + 1)) damage /= 0.75f;
        return damage(damage, level + 1);
    }
}
