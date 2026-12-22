package wocai.relics;

import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.relics.AbstractRelic;

public class CenturionKnife extends YeLinRelic {
    public static final String ID = "wocai:CenturionKnife";

    public CenturionKnife() { super(ID, RelicTier.COMMON, LandingSound.CLINK); }
    @Override public AbstractRelic makeCopy() { return new CenturionKnife(); }
    @Override public void atPreBattle() { grayscale = false; }
    @Override public void onVictory() { grayscale = false; }

    @Override public void onUseCard(AbstractCard card, UseCardAction action) {
        if (grayscale || card.type != AbstractCard.CardType.ATTACK) return;
        grayscale = true;
        flash();
        addToBot(new GainEnergyAction(1));
    }
}
