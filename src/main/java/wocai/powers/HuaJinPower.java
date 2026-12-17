package wocai.powers;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.powers.DrawCardNextTurnPower;
import wocai.block.HuaJinCounter;

public class HuaJinPower extends TaijiPower {
    public static final String POWER_ID = "wocai:HuaJinPower";
    private final HuaJinCounter counter = new HuaJinCounter();

    public HuaJinPower(AbstractCreature player) {
        owner = player;
        ID = POWER_ID;
        name = CardCrawlGame.languagePack.getPowerStrings(ID).NAME;
        type = PowerType.BUFF;
        loadTaiji("huajin");
        counter.armDraw();
        updateDescription();
    }

    @Override public void stackPower(int ignored) {
        counter.armDraw();
        updateDescription();
    }

    public void gain(int gained) {
        counter.gain(gained);
        updateDescription();
    }

    public void spend(int lost) {
        counter.spend(lost);
        updateDescription();
    }

    public void beginHit(int damage) { counter.beginHit(damage); }

    public void finishHit() {
        if (counter.finishHit()) {
            flash();
            addToBot(new ApplyPowerAction(owner, owner, new DrawCardNextTurnPower(owner, 1), 1));
        }
        updateDescription();
    }

    @Override public void atStartOfTurn() {
        counter.nextTurn();
        if (counter.previous() > 0) {
            addToBot(new ApplyPowerAction(owner, owner,
                    new FaJinCountPower(owner, counter.previous()), counter.previous()));
        }
        updateDescription();
    }

    @Override public void updateDescription() {
        amount = counter.remaining();
        String[] text = CardCrawlGame.languagePack.getPowerStrings(ID).DESCRIPTIONS;
        description = text[0] + text[1] + amount + text[2] + counter.current() + text[3];
    }
}
