package wocai.relics;

import basemod.abstracts.CustomRelic;
import com.badlogic.gdx.graphics.Texture;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.actions.common.RelicAboveCreatureAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import wocai.cards.BerserkerMode;
import wocai.util.TextureLoader;

import static wocai.WocaiMod.relicPath;

public class BorrowedImage extends CustomRelic {
    public static final String ID = "wocai:BorrowedImage";

    public BorrowedImage() {
        super(ID, icon(), RelicTier.STARTER, LandingSound.MAGICAL);
        Texture outline = TextureLoader.getTextureNull(relicPath("BorrowedImageOutline.png"));
        if (outline != null) outlineImg = outline;
    }

    private static Texture icon() {
        Texture icon = TextureLoader.getTextureNull(relicPath("BorrowedImage.png"));
        return icon != null ? icon : TextureLoader.getTexture("wocai/images/powers/large/fajin.png");
    }

    @Override public void loadLargeImg() {
        if (largeImg == null) {
            largeImg = TextureLoader.getTextureNull(relicPath("large/BorrowedImage.png"));
            if (largeImg == null) super.loadLargeImg();
        }
    }

    @Override public void atBattleStartPreDraw() {
        if (AbstractDungeon.player.hasRelic(AmyPanties.ID)) return;
        addToBot(new RelicAboveCreatureAction(AbstractDungeon.player, this));
        addToBot(new MakeTempCardInHandAction(new BerserkerMode(), 1, false));
    }

    @Override public String getUpdatedDescription() { return DESCRIPTIONS[0]; }
    @Override public AbstractRelic makeCopy() { return new BorrowedImage(); }
}
