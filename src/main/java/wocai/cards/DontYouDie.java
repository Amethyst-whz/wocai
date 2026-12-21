package wocai.cards;

import wocai.powers.AmyOrders;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.CalmAmyPower;

public class DontYouDie extends DuelCard {
    public static final String ID = "wocai:DontYouDie";

    public DontYouDie() {
        super(ID, CardType.SKILL, CardRarity.RARE, CardTarget.SELF, 1, YeLinEnums.AMY);
        baseBlock = block = 10;
        baseMagicNumber = magicNumber = 4;
        selfRetain = true;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        guard(player);
        addToBot(CalmAmyPower.issue(player, AmyOrders.Kind.DEFEND, magicNumber));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(4);
        upgradeMagicNumber(2);
    }
}
