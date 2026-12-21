package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class DontYouDie extends DuelCard {
    public static final String ID = "wocai:DontYouDie";

    public DontYouDie() {
        super(ID, CardType.SKILL, CardRarity.RARE, CardTarget.SELF, 1, YeLinEnums.AMY);
        baseBlock = block = 10;
        selfRetain = true;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        guard(player);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(4);
    }
}
