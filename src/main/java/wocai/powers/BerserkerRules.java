package wocai.powers;

/** Pure combat rules shared by previews and resolution. */
public final class BerserkerRules {
    private BerserkerRules() {}

    public static boolean belowHalf(int hp, int maxHp) {
        return 2L * hp < maxHp;
    }

    public static float damage(float base, int hp, int maxHp) {
        // Leave rounding to the game after all modifiers.
        return base * (belowHalf(hp, maxHp) ? 170 : 135) / 100f;
    }

    public enum Mode {
        ORDINARY, CLEAR, TRUE;

        public float damageFor(float base, int hp, int maxHp) {
            if (this == TRUE) return base * 2;
            if (this == CLEAR) return base * 1.5f;
            return damage(base, hp, maxHp);
        }
    }

    public static int shieldBonus(int lastKillMaxHp) {
        return lastKillMaxHp / 5;
    }

    public static int missingHealthCost(boolean active, int paid, int limit) {
        return active ? (Math.max(0, limit - paid) + 2) / 3 : 0;
    }

    public static boolean canStart(boolean active, Mode mode, int damageThisTurn) {
        return !active && (mode != Mode.ORDINARY || damageThisTurn == 0);
    }

    public static final class Hits {
        private int progress;
        public int progress() { return progress; }
        public boolean recordHit() { return advance(1); }
        public boolean afterAttackLoss() { return advance(2); }
        private boolean advance(int n) {
            progress += n;
            if (progress < 10) return false;
            progress -= 10;
            return true;
        }
    }
}
