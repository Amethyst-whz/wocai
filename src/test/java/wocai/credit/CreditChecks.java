package wocai.credit;

import java.util.Random;
import static wocai.credit.CreditAccount.Outcome.*;

public final class CreditChecks {
    private static void check(boolean condition) {
        if (!condition) throw new AssertionError();
    }

    public static void main(String[] args) {
        CreditAccount account = new CreditAccount();
        check(!account.due(1) && account.due(2) && !account.due(3));
        account.charge(80, 80);
        check(account.outcome() == UNUSED);
        check(account.afterPurchase(30, 75) == -45);
        account.charge(30, 75);
        account.charge(0, 140);
        check(account.debt() == 185);
        check(account.repay(0) == 0 && account.debt() == 185);
        check(account.repay(15) == 0 && account.debt() == 170);
        check(account.repay(180) == 10 && account.outcome() == REPAID);
        account.charge(10, 11);
        check(account.outcome() == DEFAULTED);

        for (int owed = 49; owed <= 51; owed++) {
            CreditAccount bill = new CreditAccount();
            bill.charge(0, owed);
            check(bill.outcome() == DEFAULTED);
            // Tiny House after the boss fight, before committing to the next act.
            int cash = bill.repay(50);
            check(cash == Math.max(0, 50 - owed));
            check(bill.outcome() == (owed == 51 ? DEFAULTED : REPAID));
        }
        CreditAccount large = new CreditAccount();
        large.charge(0, Integer.MAX_VALUE);
        large.charge(0, Integer.MAX_VALUE);
        check(large.debt() == 2L * Integer.MAX_VALUE);

        Random random = new Random(350);
        CreditAccount run = new CreditAccount();
        int cash = 99;
        long expected = cash;
        for (int i = 0; i < 10000; i++) {
            int amount = random.nextInt(350);
            switch (random.nextInt(3)) {
                case 0:
                    check(run.afterPurchase(cash, amount) == expected - amount);
                    run.charge(cash, amount);
                    cash = Math.max(0, cash - amount);
                    expected -= amount;
                    break;
                case 1:
                    cash = run.repay(cash + amount);
                    expected += amount;
                    break;
                default:
                    // Forced loss bypasses the credit path.
                    expected -= Math.min(cash, amount);
                    cash = Math.max(0, cash - amount);
            }
            check(cash - run.debt() == expected);
            check(cash == 0 || run.debt() == 0);
            check((run.outcome() == DEFAULTED) == (expected < 0));
        }
        System.out.println("Black card checks passed");
    }
}
