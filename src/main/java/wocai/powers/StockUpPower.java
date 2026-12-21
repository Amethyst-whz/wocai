package wocai.powers;

import com.megacrit.cardcrawl.actions.common.HealAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;

public class StockUpPower extends DuelPower {
    public static final String POWER_ID = "wocai:StockUp";
    private int regular, upgraded;

    public StockUpPower(AbstractPlayer player, int cap) {
        super(POWER_ID, player, cap, "regen", PowerType.BUFF);
        record(cap);
    }

    private void record(int cap) {
        if (cap == 6) upgraded++;
        else regular++;
    }

    @Override public void stackPower(int cap) {
        record(cap);
        super.stackPower(cap);
        updateDescription();
    }

    @Override public void atStartOfTurn() {
        // Snapshot before GameActionManager clears Block, including any marked portion exactly once.
        int units = owner.currentBlock / 3;
        int heal = regular * Math.min(4, units) + upgraded * Math.min(6, units);
        flash();
        addToBot(new RemoveSpecificPowerAction(owner, owner, this));
        if (heal > 0) addToBot(new HealAction(owner, owner, heal));
    }
}
