package wocai.powers;

import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.cards.HeadOn;
import wocai.cards.OpeningStrike;

public class UnstoppablePower extends DuelPower {
    public static final String POWER_ID = "wocai:Unstoppable";

    public UnstoppablePower(AbstractCreature player, int amount) {
        super(POWER_ID, player, amount, "armor", PowerType.BUFF);
    }

    @Override public void onPlayCard(AbstractCard card, AbstractMonster target) {
        if (card.type != AbstractCard.CardType.ATTACK) return;
        int level = BerserkerModePower.level(owner);
        if (card instanceof HeadOn || card instanceof OpeningStrike) level++;
        int slots = level >= 3 ? 2 : 1;
        // The action manager adds the current card to history after onPlayCard.
        for (AbstractCard prior : AbstractDungeon.actionManager.cardsPlayedThisTurn)
            if (prior.type == AbstractCard.CardType.ATTACK && --slots == 0) return;
        flash();
        addToBot(new GainBlockAction(owner, owner, amount));
    }
}
