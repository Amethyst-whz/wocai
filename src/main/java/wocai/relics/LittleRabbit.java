package wocai.relics;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.ArtifactPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;

public class LittleRabbit extends BaseRelic {
    public static final String ID = "wocai:LittleRabbit";

    public LittleRabbit() { super(ID, "example", RelicTier.SPECIAL, LandingSound.MAGICAL); }
    @Override public AbstractRelic makeCopy() { return new LittleRabbit(); }
    @Override public String getUpdatedDescription() { return DESCRIPTIONS[0]; }

    @Override public void atBattleStartPreDraw() {
        AbstractPlayer p = AbstractDungeon.player;
        flash();
        addToTop(new ApplyPowerAction(p, p, new ArtifactPower(p, 1), 1));
    }
}
