package wocai.powers;

import java.util.List;
import wocai.powers.AmyOrders.Order;
import static wocai.powers.AmyOrders.Kind.*;

/** Offline checks. No game initialization or save files. */
public final class AmyOrderChecks {
    private static void check(boolean ok, String event) {
        if (!ok) throw new AssertionError(event);
    }

    public static void main(String[] args) {
        AmyOrders book = new AmyOrders();
        book.issue(MIX, 1);
        book.issue(TEAM, 1);
        check(book.play(false, false, true, false, "AMY").isEmpty(), "first skill");
        book.issue(YELIN, 4);
        check(book.play(true, true, false, true, "YE_LIN").isEmpty(), "ignore autoplay");
        check(!book.completed(), "no early discount");
        List<Order> done = book.play(false, true, false, true, "YE_LIN");
        check(done.size() == 3 && done.get(0).kind == MIX && done.get(1).kind == TEAM
                && done.get(2).reward == 4, "three simultaneous rewards");
        check(book.completed() && book.pending().isEmpty(), "discount while no pending orders");
        check(book.assist(done.get(0)).isEmpty(), "no double assist");
        book.finish(0);
        check(!book.completed(), "no carry");
        book.issue(SKILLS, 6);
        book.issue(HITS, 3);
        book.issue(MIX, 1);
        check(book.play(false, true, false, false, "AMY").isEmpty(), "attack first");
        check(book.hit().isEmpty() && book.hit().isEmpty(), "first two hits");
        book.issue(HITS, 2);
        check(book.hit().get(0).reward == 3 && book.pending().get(2).progress() == 1, "late order has its own progress");
        check(book.play(false, false, true, false, "WINNIE").get(0).kind == MIX, "skill completes mix before choice");
        Order second = book.pending().get(1);
        check(book.assist(second).get(0).reward == 2 && book.pending().size() == 1, "select only second");
        check(book.play(false, false, false, false, null).isEmpty(), "other cards allowed");
        check(book.play(false, false, true, false, "AMY").get(0).reward == 6, "second skill");
        book.finish(10);
        book.issue(TEAM, 1);
        book.play(false, false, true, false, "AMY");
        book.play(false, true, false, false, "AMY");
        book.play(false, false, true, false, null);
        check(!book.completed(), "same character and unassigned cards");
        check(book.play(false, false, false, false, "SHU_SHA").size() == 1, "partner power counts");
        for (int block = 0; block <= 40; block++) {
            book.issue(DEFEND, 4);
            book.issue(DEFEND, 6);
            book.issue(SKILLS, 7);
            check(book.finish(block).size() == (block >= 20 ? 2 : 0), "end snapshot " + block);
            check(book.pending().isEmpty() && !book.completed(), "expiry");
        }
        book.issue(DEFEND, 4);
        check(book.assist(book.pending().get(0)).get(0).reward == 4 && book.finish(20).isEmpty(), "assisted heal once");
        System.out.println("Amy optional orders passed");
    }
}
