package wocai.relics;

import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import wocai.cards.ClearBerserker;
import wocai.enums.YeLinEnums;
import wocai.util.TextureLoader;

public class AmyPanties extends CustomRelic {
    public static final String ID = "wocai:AmyPanties";

    public AmyPanties() {
        super(ID, TextureLoader.getTexture("wocai/images/powers/large/huajin.png"),
                RelicTier.BOSS, LandingSound.FLAT);
        BaseRelic.loadPackagedArt(this, "AmyPanties");
    }

    @Override public boolean canSpawn() {
        AbstractPlayer p = AbstractDungeon.player;
        return p != null && p.chosenClass == YeLinEnums.YELIN && p.hasRelic(BorrowedImage.ID) && !p.hasRelic(ID);
    }

    @Override public void bossObtainLogic() {
        super.bossObtainLogic();
        // An instant replacement skips the usual relic landing animation which reopens Proceed.
        if (isDone && isObtained && AbstractDungeon.getCurrRoom() instanceof com.megacrit.cardcrawl.rooms.TreasureRoomBoss) {
            AbstractDungeon.getCurrRoom().rewardPopOutTimer = 0.25f;
            AbstractDungeon.overlayMenu.proceedButton.show();
        }
    }

    @Override public void obtain() {
        AbstractPlayer p = AbstractDungeon.player;
        int slot = p.relics.indexOf(p.getRelic(BorrowedImage.ID));
        if (slot < 0) super.obtain();
        else instantObtain(p, slot, true);
    }

    // Some acquisition paths (including the console) skip obtain().
    @Override public void onEquip() {
        AbstractPlayer p = AbstractDungeon.player;
        if (p.hasRelic(BorrowedImage.ID)) p.loseRelic(BorrowedImage.ID);
    }

    @Override public void atBattleStartPreDraw() {
        addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
        addToBot(new MakeTempCardInHandAction(new ClearBerserker(), 1, false));
    }

    @Override public String getUpdatedDescription() { return DESCRIPTIONS[0]; }
    @Override public AbstractRelic makeCopy() { return new AmyPanties(); }
}
