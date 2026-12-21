package wocai.relics;

import basemod.abstracts.CustomRelic;
import com.badlogic.gdx.graphics.Texture;
import wocai.util.TextureLoader;
import static wocai.WocaiMod.relicPath;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.MetallicizePower;

public class YeLin_Relic extends CustomRelic {
    public static final String ID = "wocai:YeLin_Relic";

    public static final String IMG = "wocai/images/relics/yelin.png";

    public YeLin_Relic() {
        super(ID, TextureLoader.getTexture(IMG), RelicTier.SPECIAL, LandingSound.MAGICAL);
        Texture outline = TextureLoader.getTextureNull(relicPath("outline/yelinOutline.png"));
        if (outline != null) outlineImg = outline;
    }

    @Override public void loadLargeImg() {
        if (largeImg == null) {
            largeImg = TextureLoader.getTextureNull(relicPath("large/yelin.png"));
            if (largeImg == null) super.loadLargeImg();
        }
    }

    @Override public YeLin_Relic makeCopy() { return new YeLin_Relic(); }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void atBattleStart() {
        flash();
        addToTop(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player, new MetallicizePower(AbstractDungeon.player, 2), 2));
    }
}