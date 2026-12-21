package wocai.powers;

import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class UnstoppablePower extends DuelPower {
    public static final String POWER_ID = "wocai:Unstoppable";

    public UnstoppablePower(AbstractCreature player, int amount) {
        super(POWER_ID, player, amount, "armor", PowerType.BUFF);
    }

    @Override public void onPlayCard(AbstractCard card, AbstractMonster target) {
        if (card.type != AbstractCard.CardType.ATTACK) return;
        if (AttackHistory.count() >= 2) return;
        flash();
        addToBot(new GainBlockAction(owner, owner, amount));
    }
}
