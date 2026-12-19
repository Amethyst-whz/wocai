package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.StrengthPower;

public class JointLock extends DuelCard {
    public static final String ID = "wocai:JointLock";

    public JointLock() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.ENEMY, 1, true);
        baseMagicNumber = magicNumber = 2;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new ApplyPowerAction(target, player, new StrengthPower(target, -magicNumber), -magicNumber));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(1);
    }
}
