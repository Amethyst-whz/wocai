package wocai.credit;

/** Persist only the credit side of the balance. Vanilla gold is always spendable cash. */
public final class CreditAccount {
    private long debt;
    private boolean borrowed;

    public long debt() { return debt; }
    public enum Outcome { UNUSED, REPAID, DEFAULTED }

    public Outcome outcome() {
        if (debt > 0) return Outcome.DEFAULTED;
        return borrowed ? Outcome.REPAID : Outcome.UNUSED;
    }

    public long afterPurchase(int cash, int price) {
        return (long) cash - price - debt;
    }

    public void charge(int cash, int price) {
        if (price > cash && price > 0) {
            debt += (long) price - Math.max(0, cash);
            borrowed = true;
        }
    }

    public int repay(int cash) {
        int payment = (int) Math.min(debt, Math.max(0, cash));
        debt -= payment;
        return cash - payment;
    }

    public boolean due(int act) {
        return act == 2;
    }
}
