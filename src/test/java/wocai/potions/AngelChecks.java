package wocai.potions;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;
import static wocai.potions.AngelRules.Partner.*;
import static wocai.powers.BerserkerRules.Mode.*;

public class AngelChecks {
    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }

    public static void main(String[] args) throws Exception {
        check((int) CLEAR.damageFor(8, 1, 72) == 12 && (int) CLEAR.damageFor(8, 72, 72) == 12, "clear fixed");
        check((int) TRUE.damageFor(8, 1, 72) * (3 + AngelRules.ENERGY) == 96, "burst");
        check((int) ORDINARY.damageFor(8 + 4, 39, 80) * 3 == 60, "gray crosses half health");
        check(!AngelRules.offer(2, 24, -1, true) && !AngelRules.offer(3, 41, -1, false), "exclusive");
        check(AngelRules.offer(3, 40, -1, true) && AngelRules.offer(3, 40, 40, true), "first and reload");
        check(!AngelRules.offer(3, 43, 40, true) && !AngelRules.offer(4, 52, -1, true), "not later");

        AngelRules.Price<String> price = new AngelRules.Price<>();
        price.consider(QIN, "SideBySide", true, false, false);
        price.consider(AMY, "OnlyBodyguard", false, false, false);
        price.consider(null, "LoneWolf", true, false, false);
        price.consider(SHA, "Bottled", true, false, true);
        price.consider(SHA, "EagleEye+", true, true, false);
        check(price.count(AMY) == 0 && price.payment().isEmpty(), "missing: no partial removal");
        price.consider(AMY, "DontYouDie", true, false, false);
        check(price.payment().get(1).equals("EagleEye+"), "keep bottled");
        price.consider(SHA, "StockUp", true, false, false);
        price.consider(SHA, "NamelessBullet", true, false, false);
        check(price.count(SHA) == 4 && price.payment().equals(Arrays.asList("SideBySide", "StockUp", "DontYouDie")), "stable picks");
        for (boolean survive : new boolean[]{false, true}) {
            AngelRules.Obligation bill = new AngelRules.Obligation();
            AtomicInteger calls = new AtomicInteger();
            check(bill.settle(() -> false), "unused");
            check(bill.begin() && bill.pending() && !bill.begin(), "no stacking");
            check(bill.settle(() -> { calls.incrementAndGet(); return survive; }) == survive, "first trigger");
            check(!bill.pending() && bill.settle(() -> { calls.incrementAndGet(); return !survive; }) == survive,
                    "endTurn and endBattle agree, including revival");
            check(calls.get() == 1, "settle once");
        }
        checkHooks();
        System.out.println("Angel modes, price, shop, one-time settlement and game hooks passed");
    }

    private static void checkHooks() throws Exception {
        ClassPool pool = ClassPool.getDefault();
        String root = "com.megacrit.cardcrawl.";
        CtClass room = pool.get(root + "rooms.AbstractRoom");
        for (String name : new String[]{"endTurn","endBattle"}) {
            String hook = "endTurn".equals(name) ? "Turn" : "Battle";
            room.getDeclaredMethod(name).insertBefore("{ if (wocai.potions.AngelPayment$" + hook
                    + ".Prefix($0).isPresent()) return; }");
        }
        CtClass shop = pool.get(root + "shop.ShopScreen");
        shop.getDeclaredMethod("initPotions").insertAfter(
                "{ wocai.potions.AngelShop$Stock.Postfix($0, this.potions); }");
        CtClass helper = pool.get(root + "helpers.PotionHelper");
        helper.getDeclaredMethod("getPotions").insertAfter(
                "{ $_ = wocai.potions.AngelShop$Catalog.Postfix($_, $1, $2); }");
        helper.getDeclaredMethod("getPotion").insertBefore(
                "{ wocai.potions.AngelShop$Load.Prefix($1); }");
        java.util.ArrayList<String> run = new java.util.ArrayList<>();
        check(AngelShop.Catalog.Postfix(run, null, true).isEmpty(), "not a rarity roll");
        check(AngelShop.Catalog.Postfix(run, null, false).isEmpty(), "not normal drops");
        boolean[] escape = { false };
        for (CtMethod m : pool.get(root + "characters.AbstractPlayer").getDeclaredMethods()) {
            if (!m.getName().toLowerCase().contains("escape")) continue;
            m.instrument(new ExprEditor() {
                @Override public void edit(MethodCall call) {
                    if ("endBattle".equals(call.getMethodName())) escape[0] = true;
                }
            });
        }
        check(escape[0], "escape must settle via endBattle");
    }
}
