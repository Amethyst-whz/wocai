package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.AmyOrders;
import wocai.powers.CalmAmyPower;

public class LeftAndRight extends DuelCard {
    public static final String ID = "wocai:LeftAndRight";

    public LeftAndRight() {
        super(ID, CardType.SKILL, CardRarity.COMMON, CardTarget.SELF, 1, YeLinEnums.AMY);
        baseBlock = block = 6;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        guard(player);
        addToBot(CalmAmyPower.issue(player, AmyOrders.Kind.MIX, 1));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(3);
    }
}
