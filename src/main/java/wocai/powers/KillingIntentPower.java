package wocai.powers;

import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.powers.AbstractPower;

public class KillingIntentPower extends DuelPower {
    public static final String POWER_ID = "wocai:KillingIntent";
    private boolean activated;

    public KillingIntentPower(AbstractCreature player) {
        super(POWER_ID, player, -1, "draw", PowerType.BUFF);
    }

    private void gain() {
        flash();
        addToBot(new GainEnergyAction(1));
    }

    static void checkThreshold(AbstractCreature owner, int level) {
        AbstractPower power = owner.getPower(POWER_ID);
        if (power instanceof KillingIntentPower) ((KillingIntentPower) power).activate(level);
    }

    private void activate(int level) {
        if (activated || level < 3) return;
        activated = true;
        gain();
    }

    @Override public void onInitialApplication() {
        activate(BerserkerModePower.level(owner));
    }

    @Override public void atStartOfTurn() {
        if (activated && BerserkerModePower.level(owner) >= 3) gain();
    }
}
