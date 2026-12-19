package wocai.relics;

import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import wocai.cards.BerserkerMode;
import wocai.util.TextureLoader;

public class BorrowedImage extends CustomRelic {
    public static final String ID = "wocai:BorrowedImage";

    public BorrowedImage() {
        super(ID, TextureLoader.getTexture("wocai/images/powers/large/fajin.png"),
                RelicTier.STARTER, LandingSound.MAGICAL);
    }

    @Override public void atBattleStartPreDraw() {
        addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
        addToBot(new MakeTempCardInHandAction(new BerserkerMode(), 1, false));
    }

    @Override public String getUpdatedDescription() { return DESCRIPTIONS[0]; }
    @Override public AbstractRelic makeCopy() { return new BorrowedImage(); }
}
