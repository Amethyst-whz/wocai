package wocai.cards;

import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.utility.ScryAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.AimPower;

public class LaserSight extends DuelCard implements AimCard {
    public static final String ID = "wocai:LaserSight";

    public LaserSight() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.ENEMY, 1, YeLinEnums.SHU_SHA);
        baseMagicNumber = magicNumber = 9;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new ScryAction(2));
        addToBot(new DrawCardAction(1));
        AimPower.mark(player, target, magicNumber);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(3);
    }
}
