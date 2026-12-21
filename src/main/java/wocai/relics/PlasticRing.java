package wocai.relics;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import wocai.cards.DuelCard;

public class PlasticRing extends BaseRelic {
    public static final String ID = "wocai:PlasticRing";
    private final Charges charges = new Charges();

    static final class Charges {
        private int ready;
        void reset(boolean combat) { ready = combat ? 3 : 0; }
        int remaining() { return Integer.bitCount(ready); }
        int slot(boolean yeLin, boolean xiaoQin, int cost) {
            return cost < -1 ? 0 : ready & (yeLin ? 1 : xiaoQin ? 2 : 0);
        }
        void spend(int used) { ready &= ~used; }
    }

    public PlasticRing() {
        super(ID, "example", RelicTier.SPECIAL, LandingSound.CLINK);
    }

    @Override public AbstractRelic makeCopy() { return new PlasticRing(); }
    @Override public String getUpdatedDescription() { return DESCRIPTIONS[0]; }
    @Override public void atPreBattle() { charges.reset(true); counter = charges.remaining(); }
    @Override public void onVictory() { charges.reset(false); counter = -1; }

    private int slot(AbstractCard card) {
        return charges.slot(DuelCard.isYeLin(card), DuelCard.isXiaoqin(card), card.costForTurn);
    }

    @Override public void onPlayCard(AbstractCard card, AbstractMonster target) {
        int used = slot(card);
        if (used == 0) return;
        // GameActionManager calls this before useCard charges energy.
        card.freeToPlayOnce = true;
        charges.spend(used);
        counter = charges.remaining();
        flash();
    }

    // Use the same free-play query for the cost preview and the energy check.
    // No hand-wide cost changes, so playing one card leaves all other costs intact.
    @SpirePatch(clz = AbstractCard.class, method = "freeToPlay")
    public static class Preview {
        public static boolean Postfix(boolean __result, AbstractCard __instance) {
            if (__result || AbstractDungeon.player == null || AbstractDungeon.currMapNode == null
                    || AbstractDungeon.getCurrRoom() == null
                    || AbstractDungeon.getCurrRoom().phase != AbstractRoom.RoomPhase.COMBAT) return __result;
            AbstractRelic r = AbstractDungeon.player.getRelic(ID);
            return r instanceof PlasticRing && ((PlasticRing) r).slot(__instance) != 0;
        }
    }
}
