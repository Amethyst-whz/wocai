package wocai.powers;

import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import wocai.block.HuaJinCounter;

public class HuaJinPower extends TaijiPower {
    public static final String POWER_ID = "wocai:HuaJinPower";
    private final HuaJinCounter counter;

    public HuaJinPower(AbstractCreature player, HuaJinCounter counter) {
        owner = player;
        ID = POWER_ID;
        this.counter = counter;
        name = CardCrawlGame.languagePack.getPowerStrings(ID).NAME;
        type = PowerType.BUFF;
        loadTaiji("huajin", -55f);
        updateDescription();
    }

    public void refreshAfterLoss() {
        updateDescription();
        if (amount != 0) return;
        // Do not mutate the powers list in a damage callback or clear a refilled shield.
        addToTop(new RemoveSpecificPowerAction(owner, owner, this) {
            @Override public void update() {
                if (counter.remaining() > 0 || owner.getPower(POWER_ID) != HuaJinPower.this) {
                    isDone = true;
                    return;
                }
                super.update();
            }
        });
    }

    @Override public void updateDescription() {
        amount = counter.remaining();
        String[] text = CardCrawlGame.languagePack.getPowerStrings(ID).DESCRIPTIONS;
        description = text[0] + text[1] + amount + text[2] + counter.earned() + text[3];
        if (counter.retreatsLeft() > 0) description += text[4] + counter.retreatsLeft() + text[5];
    }
}
