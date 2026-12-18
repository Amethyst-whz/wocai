package wocai.credit;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.relics.Ectoplasm;
import com.megacrit.cardcrawl.rooms.TreasureRoomBoss;
import com.megacrit.cardcrawl.screens.CombatRewardScreen;
import com.megacrit.cardcrawl.screens.select.BossRelicSelectScreen;
import com.megacrit.cardcrawl.shop.*;
import java.util.ArrayList;
import wocai.relics.BlackGoldCard;

@SpirePatch(clz = ShopScreen.class, method = "render")
public class ShopPreview {
    public static void Postfix(ShopScreen shop, SpriteBatch sb, ArrayList<StoreRelic> ___relics,
                               ArrayList<StorePotion> ___potions, boolean ___purgeHovered) {
        AbstractPlayer player = AbstractDungeon.player;
        if (!PaymentPatches.canBorrow(player)) return;
        int price = 0;
        for (AbstractCard c : shop.coloredCards) if (c.hb.hovered) price = c.price;
        for (AbstractCard c : shop.colorlessCards) if (c.hb.hovered) price = c.price;
        for (StoreRelic r : ___relics) if (!r.isPurchased && r.relic.hb.hovered) price = r.price;
        for (StorePotion p : ___potions) if (!p.isPurchased && p.potion.hb.hovered) price = p.price;
        if (shop.purgeAvailable && ___purgeHovered) price = ShopScreen.actualPurgeCost;
        long balance = CreditSave.current().afterPurchase(player.gold, price);
        if (balance >= 0) return;
        String[] text = CardCrawlGame.languagePack.getRelicStrings(BlackGoldCard.ID).DESCRIPTIONS;
        String bill = text[price > 0 ? 4 : 5] + (-balance) + text[player.hasRelic(Ectoplasm.ID) ? 7 : 6];
        draw(sb, bill);
    }

    @SpirePatch(clz = BossRelicSelectScreen.class, method = "render")
    public static class RelicWarning {
        public static void Postfix(BossRelicSelectScreen screen, SpriteBatch sb) {
            CreditAccount account = CreditSave.current();
            if (account == null || account.debt() == 0) return;
            for (AbstractRelic relic : screen.relics) {
                if (Ectoplasm.ID.equals(relic.relicId) && (relic.hb.hovered || relic == screen.touchRelic)) {
                    draw(sb, CardCrawlGame.languagePack.getRelicStrings(BlackGoldCard.ID).DESCRIPTIONS[8]);
                    return;
                }
            }
        }
    }

    @SpirePatch(clz = CombatRewardScreen.class, method = "render")
    public static class LastChance {
        public static void Postfix(CombatRewardScreen screen, SpriteBatch sb) {
            CreditAccount account = CreditSave.current();
            if (account == null || account.debt() == 0 || !account.due(AbstractDungeon.actNum)
                    || !(AbstractDungeon.getCurrRoom() instanceof TreasureRoomBoss)) return;
            String[] text = CardCrawlGame.languagePack.getRelicStrings(BlackGoldCard.ID).DESCRIPTIONS;
            draw(sb, text[5] + account.debt() + text[9]);
        }
    }

    private static void draw(SpriteBatch sb, String message) {
        FontHelper.renderFontCentered(sb, FontHelper.topPanelInfoFont, message, Settings.WIDTH / 2f,
                Settings.HEIGHT - 92f * Settings.scale, Settings.RED_TEXT_COLOR);
    }
}
