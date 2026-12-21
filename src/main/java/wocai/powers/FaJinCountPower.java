package wocai.powers;

import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.powers.AbstractPower;
import wocai.block.HuaJinCounter;

/** A single spendable balance for the player turn following a successful defense. */
public class FaJinCountPower extends TaijiPower {
    public static final String POWER_ID = "wocai:FaJinCount";

    public FaJinCountPower(AbstractCreature player, int points) {
        owner = player;
        ID = POWER_ID;
        type = PowerType.BUFF;
        isTurnBased = true;
        amount = points;
        name = CardCrawlGame.languagePack.getPowerStrings(ID).NAME;
        loadTaiji("fajin", 150f);
        updateDescription();
    }

    public static int balance(AbstractCreature player) {
        AbstractPower power = player == null ? null : player.getPower(POWER_ID);
        return power == null ? 0 : power.amount;
    }

    // Deduct synchronously so a replay cannot spend the same points twice.
    public static int spend(AbstractCreature player, int limit) {
        AbstractPower power = player.getPower(POWER_ID);
        if (!(power instanceof FaJinCountPower)) return 0;
        int paid = HuaJinCounter.payment(power.amount, limit);
        if (paid == 0) return 0;
        power.flash();
        power.amount -= paid;
        BorrowMomentumPower.onSpend(player, paid);
        power.updateDescription();
        if (power.amount == 0) ((FaJinCountPower) power).expire();
        return paid;
    }

    @Override public void updateDescription() {
        String[] text = CardCrawlGame.languagePack.getPowerStrings(ID).DESCRIPTIONS;
        description = text[0] + amount + text[keepsBalance() ? 2 : 1];
    }

    private boolean keepsBalance() {
        return owner instanceof com.megacrit.cardcrawl.characters.AbstractPlayer
                && ((com.megacrit.cardcrawl.characters.AbstractPlayer) owner).hasRelic(wocai.relics.Successor.ID);
    }

    private void expire() {
        amount = 0;
        addToTop(new RemoveSpecificPowerAction(owner, owner, this));
    }

    @Override public void atEndOfTurn(boolean isPlayer) {
        if (isPlayer && amount > 0 && !keepsBalance()) expire();
    }
}
