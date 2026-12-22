package wocai.cards;

import com.megacrit.cardcrawl.actions.common.LoseHPAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.powers.BerserkerModePower;
import wocai.powers.BerserkerRules;

public class RageRelease extends FaJinAttack {
    public RageRelease() {
        super("wocai:RageRelease", CardRarity.RARE, false, 2, 14, 12);
        exhaust = true;
    }

    @Override protected boolean canRelease(AbstractPlayer player) { return true; }

    @Override protected int extraDamage(AbstractMonster target) {
        return BerserkerModePower.uncontrolled(AbstractDungeon.player) ? jinLimit() : super.extraDamage(target);
    }

    @Override protected void beforeRelease(AbstractPlayer player, int paid) {
        // Only the actual payment contributes to Borrow Momentum.
        int loss = BerserkerRules.missingHealthCost(BerserkerModePower.uncontrolled(player), paid, jinLimit());
        if (loss > 0) addToBot(new LoseHPAction(player, player, loss));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(6);
    }
}
