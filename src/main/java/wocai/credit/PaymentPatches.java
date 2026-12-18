package wocai.credit;

import com.evacipated.cardcrawl.modthespire.lib.*;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.events.city.*;
import com.megacrit.cardcrawl.events.exordium.Cleric;
import com.megacrit.cardcrawl.events.shrines.*;
import com.megacrit.cardcrawl.shop.*;
import com.megacrit.cardcrawl.ui.panels.TopPanel;
import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.FieldAccess;
import javassist.expr.MethodCall;
import wocai.relics.BlackGoldCard;

public final class PaymentPatches {
    public static boolean canBorrow(AbstractPlayer player) {
        return player == AbstractDungeon.player && CreditSave.current() != null
                && AbstractDungeon.actNum <= 2 && player.hasRelic(BlackGoldCard.ID);
    }

    public static void pay(AbstractPlayer player, int price) {
        if (canBorrow(player) && price > player.gold) {
            CreditSave.current().charge(player.gold, price);
        }
        // Vanilla clamps cash at zero and still dispatches the shop/relic callbacks.
        player.loseGold(price);
        if (player == AbstractDungeon.player) CreditSave.collect(player);
    }

    // Only fixed purchases and explicitly voluntary trades get credit. Never give
    // the player fake cash, nor extend credit to thieves or forced gold loss.
    @SpirePatch(clz = ShopScreen.class, method = "update")
    @SpirePatch(clz = ShopScreen.class, method = "purchaseCard")
    @SpirePatch(clz = ShopScreen.class, method = "updatePurgeCard")
    @SpirePatch(clz = ShopScreen.class, method = "purchasePurge")
    @SpirePatch(clz = ShopScreen.class, method = "purgeCard")
    @SpirePatch(clz = StoreRelic.class, method = "update")
    @SpirePatch(clz = StoreRelic.class, method = "purchaseRelic")
    @SpirePatch(clz = StorePotion.class, method = "update")
    @SpirePatch(clz = StorePotion.class, method = "purchasePotion")
    @SpirePatch(clz = Cleric.class, method = SpirePatch.CONSTRUCTOR)
    @SpirePatch(clz = Cleric.class, method = "buttonEffect")
    @SpirePatch(clz = Addict.class, method = SpirePatch.CONSTRUCTOR)
    @SpirePatch(clz = Addict.class, method = "buttonEffect")
    @SpirePatch(clz = Beggar.class, method = SpirePatch.CONSTRUCTOR)
    @SpirePatch(clz = Beggar.class, method = "buttonEffect")
    @SpirePatch(clz = Designer.class, method = "buttonEffect")
    @SpirePatch(clz = TheJoust.class, method = "buttonEffect")
    @SpirePatch(clz = WomanInBlue.class, method = "buttonEffect")
    @SpirePatch(clz = WeMeetAgain.class, method = "getGoldAmount")
    @SpirePatch(clz = WeMeetAgain.class, method = "buttonEffect")
    public static class Purchases {
        @SpireInstrumentPatch
        public static ExprEditor instrument() {
            return new ExprEditor() {
                @Override public void edit(FieldAccess f) throws CannotCompileException {
                    if (f.isReader() && f.getFieldName().equals("gold")
                            && f.getClassName().equals(AbstractPlayer.class.getName())) {
                        f.replace("{ $_ = wocai.credit.PaymentPatches.canBorrow($0) ? 2147483647 : $proceed(); }");
                    }
                }

                @Override public void edit(MethodCall call) throws CannotCompileException {
                    if (call.getMethodName().equals("loseGold")
                            && call.getClassName().equals(AbstractPlayer.class.getName())) {
                        call.replace("{ wocai.credit.PaymentPatches.pay($0, $1); }");
                    }
                }
            };
        }
    }

    @SpirePatch(clz = AbstractPlayer.class, method = "gainGold")
    public static class Earnings {
        public static void Postfix(AbstractPlayer player, int amount) {
            // Collect only actual cash, after Ectoplasm and all gain triggers.
            CreditSave.collect(player);
        }
    }

    public static String displayedGold(int display) {
        CreditAccount account = CreditSave.current();
        return account != null && account.debt() > 0 ? "-" + account.debt() : Integer.toString(display);
    }

    @SpirePatch(clz = TopPanel.class, method = "renderGold")
    public static class NetBalance {
        @SpireInstrumentPatch
        public static ExprEditor instrument() {
            return new ExprEditor() {
                @Override public void edit(MethodCall call) throws CannotCompileException {
                    if (call.getClassName().equals("java.lang.Integer") && call.getMethodName().equals("toString")
                            && call.getSignature().equals("(I)Ljava/lang/String;")) {
                        call.replace("{ $_ = wocai.credit.PaymentPatches.displayedGold($1); }");
                    }
                }
            };
        }
    }
}
