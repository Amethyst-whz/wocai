package wocai.relics;

import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

public class BlueBalloon extends SouvenirRelic {
    public static final String ID = "wocai:BlueBalloon";
    private int stage;

    public BlueBalloon() {
        super(ID, RelicTier.SHOP, LandingSound.FLAT, SouvenirArt.FULL);
        refresh();
    }

    @Override public int getPrice() { return SouvenirShop.BALLOON_PRICE; }
    @Override public AbstractRelic makeCopy() { return new BlueBalloon(); }
    @Override public String getUpdatedDescription() { return DESCRIPTIONS[stage]; }
    @Override public void onEquip() { refresh(); }
    @Override public void onEnterRoom(AbstractRoom room) { refresh(); }
    @Override public void atPreBattle() { refresh(); }

    private void refresh() {
        stage = SouvenirArt.stage(AbstractDungeon.actNum);
        icon(stage);
        flavorText = DESCRIPTIONS[3 + stage];
        refreshText();
    }
}
