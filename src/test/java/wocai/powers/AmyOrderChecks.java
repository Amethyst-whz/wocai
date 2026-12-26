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
        check(book.play(false, true, false, "AMY").isEmpty(), "first skill");
        book.issue(YELIN, 4);
        check(!book.completed(), "no early discount");
        List<Order> done = book.play(true, false, true, "YE_LIN");
        check(done.size() == 3 && done.get(0).kind == MIX && done.get(1).kind == TEAM
                && done.get(2).reward == 4, "three simultaneous rewards");
        check(book.completed() && book.pending().isEmpty(), "discount while no pending orders");
        check(book.assist(done.get(0)).isEmpty(), "no double assist");
        book.finish();
        check(!book.completed(), "no carry");
        book.issue(ATTACKS, 6);
        book.issue(COMMISSION, 4);
        book.issue(MIX, 1);
        book.issue(HITS, 2);
        check(book.play(false, true, false, "AMY").isEmpty(), "first automatic skill");
        done = book.play(true, false, true, "YE_LIN");
        check(done.size() == 2 && done.get(0).kind == COMMISSION && done.get(1).kind == MIX, "commission and mix");
        check(book.hit().isEmpty() && book.hit().isEmpty() && book.hit().get(0).kind == HITS, "automatic combo");
        check(book.pending().get(0).progress() == 1, "three hits are one attack");
        check(book.play(true, false, false, "AMY").get(0).kind == ATTACKS, "two attacks");
        book.finish();

        book.issue(COMMISSION, 4);
        book.issue(COMMISSION, 7);
        book.issue(HITS, 3);
        Order second = book.pending().get(1);
        check(book.assist(second).get(0).reward == 7 && book.pending().size() == 2, "select only second");
        check(book.play(false, false, false, null).isEmpty(), "other cards allowed");
        check(book.play(true, false, false, "AMY").get(0).reward == 4, "other commission pays");
        book.finish();
        check(book.pending().isEmpty() && !book.completed(), "expire after turn");

        book.issue(EXTRACT, 10);
        check(book.play(true, false, false, "AMY").isEmpty(), "attack does not advance rescue");
        check(book.play(false, true, false, "SHU_SHA").isEmpty(), "first rescue skill");
        check(book.pending().get(0).progress() == 1, "one skill left");
        check(book.play(false, false, false, null).isEmpty(), "intervening power");
        done = book.play(false, true, true, "YE_LIN");
        check(done.size() == 1 && done.get(0).kind == EXTRACT && done.get(0).reward == 10,
                "second skill offers one rescue choice");
        check(book.play(false, true, false, "AMY").isEmpty(), "no repeat");
        book.issue(EXTRACT, 10);
        check(book.assist(book.pending().get(0)).get(0).kind == EXTRACT, "Winnie can finish rescue");
        book.issue(EXTRACT, 10);
        book.play(false, true, true, "YE_LIN");
        book.finish();
        check(book.play(false, true, true, "YE_LIN").isEmpty() && book.pending().isEmpty(), "no carry");
        book.issue(EXPOSE, 2);
        book.issue(ATTACKS, 6);
        check(book.play(true, false, true, "YE_LIN").isEmpty(), "first attack advances both");
        check(book.hit().isEmpty() && book.hit().isEmpty(), "hits do not count as cards");
        check(book.play(false, true, false, "AMY").isEmpty(), "intervening skill allowed");
        done = book.play(true, false, false, "AMY");
        check(done.size() == 2 && done.get(0).kind == EXPOSE && done.get(0).reward == 2
                && done.get(1).kind == ATTACKS && done.get(1).reward == 6, "both rewards");
        check(book.play(true, false, false, null).isEmpty(), "no repeated vulnerability");
        book.issue(EXPOSE, 1);
        check(book.assist(book.pending().get(0)).get(0).reward == 1, "assist grants base vulnerability");
        book.finish();
        AmyOrders.Tips shared = new AmyOrders.Tips();
        shared.complete(EXPOSE);
        check(shared.activate() == 10 && shared.complete(ATTACKS) == 0, "two attacks share a tip");
        AmyOrders.Tips tips = new AmyOrders.Tips();
        check(tips.complete(TEAM) == 0 && tips.complete(TEAM) == 0, "record before playing tips");
        check(tips.activate() == 10 && tips.activate() == 0, "one payout even with duplicate tips");
        check(tips.complete(TEAM) == 0 && tips.complete(HITS) == 10, "only new kinds earn money");
        int total = 20;
        for (int i = 0; i < 20; i++)
            for (AmyOrders.Kind k : AmyOrders.Kind.values()) total += tips.complete(k);
        check(total == 70, "bounded gold");
        check(new AmyOrders.Tips().activate() == 0, "fresh combat");
        for (int i = 1; i <= 30; i++) {
            check((wocai.relics.SupportClock.untilVolley(i) == 0) == (i % 5 == 3), "volley turn " + i);
        }
        java.util.List<Byte> moves = new java.util.ArrayList<>(java.util.Arrays.asList((byte) 3, (byte) 6));
        int[] tries = {0};
        check(!MoveTrials.find(moves, (byte) 6, () -> {
            check(moves.size() == 1, "discard failed attacks");
            moves.add((byte) ++tries[0]);
            return false;
        }), "attack-only enemy keeps original move");
        check(tries[0] == 8 && moves.size() == 2 && moves.get(1) == 6, "bounded retry and restored history");
        check(MoveTrials.find(moves, (byte) 6, () -> {
            moves.add((byte) ++tries[0]);
            return tries[0] == 10;
        }) && moves.size() == 2 && moves.get(0) == 3 && moves.get(1) == 10, "replace only scheduled move");
        System.out.println("Amy orders, tips, support timing and move history passed");
    }
}
