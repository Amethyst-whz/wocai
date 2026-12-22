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

    // Vanilla picks the SHOP relic. Correct its price after jitter, ascension and discounts.
    private static void fixBalloonPrice(ArrayList<StoreRelic> relics) {
        for (StoreRelic item : relics)
            if (item.relic instanceof BlueBalloon) item.price = BALLOON_PRICE;
    }

    @SpirePatch(clz = ShopScreen.class, method = "init")
    public static class Stock {
        // SpirePatch binds all original arguments by position before injecting ___relics.
        public static void Postfix(ShopScreen shop, ArrayList<AbstractCard> coloredCards,
                                   ArrayList<AbstractCard> colorlessCards, ArrayList<StoreRelic> ___relics) {
            AbstractPlayer p = AbstractDungeon.player;
            if (p == null || p.chosenClass != YeLinEnums.YELIN) return;
            fixBalloonPrice(___relics);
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
        public static void Postfix(ShopScreen shop, float multiplier, boolean affectPurge,
                                   ArrayList<StoreRelic> ___relics) {
            fixBalloonPrice(___relics);
            for (AbstractCard c : shop.colorlessCards)
                if (c instanceof ResidentProgram) c.price = PROGRAM_PRICE;
        }
    }
}
