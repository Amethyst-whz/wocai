package wocai.powers;

import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.powers.AbstractPower;

public class SparringPower extends DuelPower {
    public static final String POWER_ID = "wocai:Sparring";

    public SparringPower(AbstractCreature player, int amount) {
        super(POWER_ID, player, amount, "dexterity", PowerType.BUFF);
        isTurnBased = true;
    }

    public static int consume(AbstractCreature player) {
        AbstractPower power = player.getPower(POWER_ID);
        if (!(power instanceof SparringPower) || power.amount <= 0) return 0;
        int bonus = power.amount;
        power.flash();
        ((SparringPower) power).clear();
        return bonus;
    }

    private void clear() {
        amount = 0;
        addToTop(new RemoveSpecificPowerAction(owner, owner, this));
    }

    @Override public void atEndOfTurn(boolean isPlayer) {
        if (isPlayer && amount > 0) clear();
    }
}
