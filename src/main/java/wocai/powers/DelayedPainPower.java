package wocai.powers;

import com.megacrit.cardcrawl.actions.common.LoseHPAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;

/** Delayed HP payment is not a removable Weak/Frail-style debuff. */
public class DelayedPainPower extends DuelPower {
    public static final String POWER_ID = "wocai:DelayedPain";

    public DelayedPainPower(AbstractCreature player, int amount) {
        super(POWER_ID, player, amount, "rupture", PowerType.BUFF);
        isTurnBased = true;
    }

    @Override public void atStartOfTurn() {
        flash();
        addToBot(new LoseHPAction(owner, owner, amount));
        addToBot(new RemoveSpecificPowerAction(owner, owner, this));
    }
}
