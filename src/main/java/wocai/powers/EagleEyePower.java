package wocai.powers;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;

public class EagleEyePower extends DuelPower {
    public static final String POWER_ID = "wocai:EagleEye";
    private int copies;

    public EagleEyePower(AbstractPlayer player, int bonus) {
        super(POWER_ID, player, bonus, "focus", PowerType.BUFF);
        copies = 1;
        updateDescription();
    }

    @Override public void stackPower(int bonus) {
        copies++;
        super.stackPower(bonus);
        updateDescription();
    }

    @Override public void updateDescription() {
        String[] parts = CardCrawlGame.languagePack.getPowerStrings(ID).DESCRIPTIONS;
        description = parts[0] + amount + parts[1] + (3 * copies) + parts[2];
    }

    void aim(AbstractPlayer player, boolean attacked, boolean scried) {
        if (attacked && !scried) return;
        flash();
        // Independent applications so one Artifact only blocks the first bonus.
        if (!attacked) AimPower.markAll(player, amount);
        if (scried) AimPower.markAll(player, 3 * copies);
    }
}
