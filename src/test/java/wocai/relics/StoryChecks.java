package wocai.relics;

public final class StoryChecks {
    private static void check(boolean value) {
        if (!value) throw new AssertionError("Story relic check");
    }

    public static void main(String[] args) {
        PlasticRing.Charges charges = new PlasticRing.Charges();
        for (boolean firstYeLin : new boolean[] { true, false }) {
            charges.reset(true);
            check(charges.remaining() == 2 && charges.slot(false, false, 1) == 0);
            check(charges.slot(true, false, -2) == 0);
            int first = charges.slot(firstYeLin, !firstYeLin, 0);
            check(first != 0 && first == charges.slot(firstYeLin, !firstYeLin, 3));
            charges.spend(first);
            check(charges.remaining() == 1 && charges.slot(firstYeLin, !firstYeLin, 1) == 0);
            charges.spend(charges.slot(!firstYeLin, firstYeLin, -1));
            check(charges.remaining() == 0);
            charges.reset(false);
            check(charges.slot(false, true, 1) == 0);
        }
        check(SupportClock.openingMode(2) == 0 && SupportClock.openingMode(3) == -1);
        check(SupportClock.openingMode(4) == -1);
        check(SupportClock.untilWarning(4) == 1 && SupportClock.untilWarning(5) == 0);
        System.out.println("Ring charges and act transition passed");
    }
}
