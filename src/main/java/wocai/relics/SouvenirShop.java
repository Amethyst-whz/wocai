package wocai.relics;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.shop.ShopScreen;
import com.megacrit.cardcrawl.shop.StoreRelic;
import java.util.ArrayList;
import wocai.cards.ResidentProgram;
import wocai.enums.YeLinEnums;

public final class SouvenirShop {
    static final int BALLOON_PRICE = 5;
    static final int PROGRAM_PRICE = 50;

    static boolean offer(int firstShop, int floor, boolean owned) {
        return !owned && (firstShop < 0 || firstShop == floor);
    }

    // Append after price jitter and ascension. Standard purchases still handle credit, metrics and refunds.
    @SpirePatch(clz = ShopScreen.class, method = "init")
    public static class Stock {
        public static void Postfix(ShopScreen shop, ArrayList<StoreRelic> ___relics) {
            AbstractPlayer p = AbstractDungeon.player;
            if (p == null || p.chosenClass != YeLinEnums.YELIN) return;
            if (!p.hasRelic(BlueBalloon.ID) && ___relics.stream().noneMatch(r -> r.relic instanceof BlueBalloon)) {
                // StoreRelic uses slot only for x. Skip the purge card at x=1554.
                StoreRelic balloon = new StoreRelic(new BlueBalloon(), 5, shop);
                balloon.price = BALLOON_PRICE;
                ___relics.add(balloon);
            }
            if (!p.hasRelic(XiaoyinWatch.ID)) return;
            XiaoyinWatch watch = (XiaoyinWatch) p.getRelic(XiaoyinWatch.ID);
            if (watch.counter < 0) watch.setCounter(AbstractDungeon.floorNum);
            if (!offer(watch.counter, AbstractDungeon.floorNum, p.masterDeck.findCardById(ResidentProgram.ID) != null)
                    || shop.colorlessCards.stream().anyMatch(c -> c instanceof ResidentProgram)) return;
            ResidentProgram program = new ResidentProgram();
            program.price = PROGRAM_PRICE;
            shop.colorlessCards.add(0, program);
            position(shop);
        }
    }

    // Opening a relic popup and returning to the shop can lay out the cards again.
    private static void position(ShopScreen shop) {
        if (shop.colorlessCards.size() != 3) return;
        for (int i = 0; i < 3; ++i) {
            AbstractCard c = shop.colorlessCards.get(i);
            c.current_x = c.target_x = (190f + i * 255f) * Settings.xScale;
        }
    }

    @SpirePatch(clz = ShopScreen.class, method = "setStartingCardPositions")
    public static class Layout {
        public static void Postfix(ShopScreen shop) {
            if (shop.colorlessCards.stream().anyMatch(c -> c instanceof ResidentProgram)) position(shop);
        }
    }

    @SpirePatch(clz = ShopScreen.class, method = "applyDiscount")
    public static class FixedPrices {
        public static void Postfix(ShopScreen shop, ArrayList<StoreRelic> ___relics) {
            for (StoreRelic item : ___relics)
                if (item.relic instanceof BlueBalloon) item.price = BALLOON_PRICE;
            for (AbstractCard c : shop.colorlessCards)
                if (c instanceof ResidentProgram) c.price = PROGRAM_PRICE;
        }
    }
}
