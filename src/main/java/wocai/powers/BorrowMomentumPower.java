package wocai.powers;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.powers.AbstractPower;
import wocai.block.DeflectionRules;
import wocai.block.HuaJinBlock;

public class BorrowMomentumPower extends DuelPower {
    public static final String POWER_ID = "wocai:BorrowMomentum";
    private final DeflectionRules.Momentum progress = new DeflectionRules.Momentum();

    public BorrowMomentumPower(AbstractPlayer player, int value) {
        super(POWER_ID, player, value, "dexterity", PowerType.BUFF);
    }

    public static void onSpend(AbstractCreature player, int paid) {
        AbstractPower power = player.getPower(POWER_ID);
        if (power instanceof BorrowMomentumPower) ((BorrowMomentumPower) power).applySpend(paid);
    }

    private void applySpend(int paid) {
        int times = progress.spend(paid);
        updateDescription();
        if (times > 0) {
            flash();
            addToBot(new HuaJinBlock((AbstractPlayer) owner, amount * times, false));
        }
    }

    @Override public void updateDescription() {
        String[] parts = CardCrawlGame.languagePack.getPowerStrings(ID).DESCRIPTIONS;
        // DuelPower requests the initial description before subclass fields are initialized.
        description = parts[0] + amount + parts[1] + (progress == null ? 0 : progress.progress()) + parts[2];
    }
}
