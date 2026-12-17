package wocai.powers;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.DrawCardNextTurnPower;
import wocai.block.HuaJinCounter;

public class HuaJinPower extends AbstractPower {
    public static final String POWER_ID = "wocai:HuaJinPower";
    private final HuaJinCounter counter = new HuaJinCounter();

    public HuaJinPower(AbstractCreature player) {
        owner = player;
        ID = POWER_ID;
        name = CardCrawlGame.languagePack.getPowerStrings(ID).NAME;
        type = PowerType.BUFF;
        loadRegion("buffer");
        counter.armDraw();
        updateDescription();
    }

    @Override public void stackPower(int ignored) {
        counter.armDraw();
        updateDescription();
    }

    public void resolveHit(int incoming, int absorbed) {
        if (counter.resolveHit(incoming, absorbed)) {
            flash();
            addToBot(new ApplyPowerAction(owner, owner, new DrawCardNextTurnPower(owner, 1), 1));
        }
        updateDescription();
    }

    @Override public void atStartOfTurn() {
        counter.nextTurn();
        updateDescription();
    }

    @Override public void updateDescription() {
        amount = counter.current();
        String[] text = CardCrawlGame.languagePack.getPowerStrings(ID).DESCRIPTIONS;
        description = text[0] + text[1] + amount + text[2] + counter.previous() + text[3];
    }
}
