package wocai.powers;

import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.powers.AbstractPower;

public class SparringPower extends DuelPower {
    public static final String POWER_ID = "wocai:Sparring";
    private static final String REPEAT = "wocai:SparringPlus";

    public SparringPower(AbstractCreature player, boolean repeat) {
        super(repeat ? REPEAT : POWER_ID, player, 4, "dexterity", PowerType.BUFF);
        isTurnBased = repeat;
    }

    @Override public void stackPower(int added) {
        if (!isTurnBased) super.stackPower(added);
        updateDescription();
    }

    public static int bonus(AbstractCreature player) {
        return value(player.getPower(POWER_ID)) + value(player.getPower(REPEAT));
    }

    private static int value(AbstractPower power) {
        return power == null ? 0 : Math.max(0, power.amount);
    }

    public static void afterGain(AbstractCreature player) {
        AbstractPower once = player.getPower(POWER_ID);
        if (value(once) > 0) ((SparringPower) once).clear();
        AbstractPower repeat = player.getPower(REPEAT);
        if (value(repeat) > 0) repeat.flash();
    }

    private void clear() {
        flash();
        amount = 0;
        addToTop(new RemoveSpecificPowerAction(owner, owner, this));
    }

    @Override public void atEndOfTurn(boolean isPlayer) {
        if (isPlayer && isTurnBased && amount > 0) clear();
    }
}
