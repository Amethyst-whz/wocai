package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class YieldForce extends DeflectionCard {
    public static final String ID = "wocai:YieldForce";

    public YieldForce() {
        super(ID, CardType.SKILL, CardRarity.COMMON, CardTarget.SELF, 1, false);
        baseBlock = block = 8;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        deflect(player, false);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(3);
    }
}
