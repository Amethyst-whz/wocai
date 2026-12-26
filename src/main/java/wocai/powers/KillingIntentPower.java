package wocai.powers;

import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class KillingIntentPower extends DuelPower {
    public static final String POWER_ID = "wocai:KillingIntent";

    public KillingIntentPower(AbstractCreature player) {
        super(POWER_ID, player, -1, "draw", PowerType.BUFF);
    }

    @Override public void onPlayCard(AbstractCard card, AbstractMonster target) {
        // onPlayCard precedes insertion into cardsPlayedThisTurn.
        if (card.type != AbstractCard.CardType.ATTACK || !AttackHistory.inOpeningChain()) return;
        flash();
        addToBot(new GainEnergyAction(1));
    }
}
