package wocai.relics;

public final class SupportClock {
    private SupportClock() { }
    public static int openingMode(int act) { return act < 3 ? 0 : -1; }
    public static int untilWarning(int turn) { return 5 - turn; }
    public static int untilVolley(int turn) {
        return Math.floorMod(3 - turn, 5);
    }
}
