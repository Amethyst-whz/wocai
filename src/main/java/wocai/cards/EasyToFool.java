package wocai.cards;

import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.AmyOrders;
import wocai.powers.CalmAmyPower;

public class EasyToFool extends DuelCard {
    public static final String ID = "wocai:EasyToFool";

    public EasyToFool() {
        super(ID, CardType.SKILL, CardRarity.COMMON, CardTarget.SELF, 0, YeLinEnums.AMY);
        baseMagicNumber = magicNumber = 4;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new DrawCardAction(1));
        addToBot(CalmAmyPower.issue(player, AmyOrders.Kind.YELIN, magicNumber));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(2);
    }
}
