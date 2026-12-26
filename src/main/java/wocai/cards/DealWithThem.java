package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.AmyOrders;
import wocai.powers.CalmAmyPower;

public class DealWithThem extends DuelCard {
    public static final String ID = "wocai:DealWithThem";

    public DealWithThem() {
        super(ID, CardType.SKILL, CardRarity.COMMON, CardTarget.ALL_ENEMY, 2, YeLinEnums.AMY);
        baseMagicNumber = magicNumber = 1;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        weakenAndExposeAll(player, magicNumber, 1);
        addToBot(CalmAmyPower.issue(player, AmyOrders.Kind.EXPOSE, magicNumber));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(1);
    }
}
