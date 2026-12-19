package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class RedirectForce extends DeflectionCard {
    public static final String ID = "wocai:RedirectForce";

    public RedirectForce() {
        super(ID, CardType.SKILL, CardRarity.COMMON, CardTarget.SELF, 2, false);
        baseBlock = block = 14;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        deflect(player, false);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(4);
    }
}
