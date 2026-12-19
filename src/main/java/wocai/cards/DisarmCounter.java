package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.ArtifactPower;
import com.megacrit.cardcrawl.powers.GainStrengthPower;
import com.megacrit.cardcrawl.powers.StrengthPower;

public class DisarmCounter extends DuelCard {
    public static final String ID = "wocai:DisarmCounter";

    public DisarmCounter() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.ENEMY, 1, false);
        baseBlock = block = 5;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        guard(player);
        addToBot(new ApplyPowerAction(target, player, new StrengthPower(target, -2), -2));
        if (!target.hasPower(ArtifactPower.POWER_ID))
            addToBot(new ApplyPowerAction(target, player, new GainStrengthPower(target, 2), 2));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(3);
    }
}
