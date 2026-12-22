package wocai.relics;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.PowerTip;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.rooms.ShopRoom;
import com.megacrit.cardcrawl.shop.StoreRelic;

public class ArcadeToken extends YeLinRelic {
    public static final String ID = "wocai:ArcadeToken";
    private static final int SPENT = -2;
    private int purchasePrice;

    public ArcadeToken() { super(ID, RelicTier.SHOP, LandingSound.CLINK); }
    @Override public AbstractRelic makeCopy() { return new ArcadeToken(); }

    // The shop equips this exact instance, then Courier may replace the slot.
    // Only onEquip commits the quote. A declined purchase gives no credit.
    @SpirePatch(clz = StoreRelic.class, method = "purchaseRelic")
    public static class Quote {
        public static void Prefix(StoreRelic __instance) {
            if (__instance.relic instanceof ArcadeToken) {
                ((ArcadeToken) __instance.relic).purchasePrice = __instance.price;
            }
        }
    }

    // The vanilla saved relic counter holds the entire balance, not a list of wins.
    @Override public void onEquip() { setCounter(purchasePrice); }

    @Override public void onVictory() {
        if (counter < 0 || AbstractDungeon.getCurrRoom().smoked || AbstractDungeon.player.isEscaping) return;
        counter += 15;
        flash();
    }

    @Override public void justEnteredRoom(AbstractRoom room) {
        if (!(room instanceof ShopRoom) || counter < 0) return;
        int payout = counter;
        setCounter(SPENT);
        flash();
        if (payout > 0) AbstractDungeon.player.gainGold(payout);
    }

    @Override public String getUpdatedDescription() {
        return DESCRIPTIONS[counter == SPENT ? 1 : 0];
    }

    @Override public void setCounter(int value) {
        super.setCounter(value);
        grayscale = value == SPENT;
        description = getUpdatedDescription();
        tips.clear();
        tips.add(new PowerTip(name, description));
        initializeTips();
    }
}
