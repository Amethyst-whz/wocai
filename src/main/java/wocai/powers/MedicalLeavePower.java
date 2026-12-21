package wocai.powers;

import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import wocai.cards.MedicalLeave;

public class MedicalLeavePower extends DuelPower {
    public MedicalLeavePower(AbstractPlayer player) {
        super(MedicalLeave.ID, player, -1, "entangle", PowerType.BUFF);
        isTurnBased = true;
    }

    @Override public boolean canPlayCard(AbstractCard card) {
        return card.type != AbstractCard.CardType.ATTACK;
    }

    @Override public void atEndOfTurn(boolean isPlayer) {
        if (isPlayer) addToBot(new RemoveSpecificPowerAction(owner, owner, this));
    }
}
