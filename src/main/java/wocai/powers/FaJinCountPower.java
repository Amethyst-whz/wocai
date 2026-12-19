package wocai.powers;

import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;

/** Display only. Does not grant attacks, damage multipliers or a stance. */
public class FaJinCountPower extends TaijiPower {
    public static final String POWER_ID = "wocai:FaJinCount";

    public FaJinCountPower(AbstractCreature player, int previous) {
        owner = player;
        ID = POWER_ID;
        type = PowerType.BUFF;
        isTurnBased = true;
        amount = previous;
        name = CardCrawlGame.languagePack.getPowerStrings(ID).NAME;
        loadTaiji("fajin", 150f);
        updateDescription();
    }

    @Override public void updateDescription() {
        String[] text = CardCrawlGame.languagePack.getPowerStrings(ID).DESCRIPTIONS;
        description = text[0] + amount + text[1];
    }

    @Override public void atEndOfTurn(boolean isPlayer) {
        if (isPlayer) addToBot(new RemoveSpecificPowerAction(owner, owner, ID));
    }
}
