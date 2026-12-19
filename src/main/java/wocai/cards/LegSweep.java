package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import wocai.powers.BerserkerModePower;

public class LegSweep extends DuelCard {
    public LegSweep() {
        super("wocai:LegSweep", CardType.ATTACK, CardRarity.COMMON, CardTarget.ENEMY, 1, false);
        baseDamage = damage = 7;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        hit(player, target, damage);
        if (BerserkerModePower.raisedThisTurn(player))
            addToBot(new ApplyPowerAction(target, player, new VulnerablePower(target, 1, false), 1));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
    }
}
