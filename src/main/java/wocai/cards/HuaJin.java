package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class HuaJin extends DeflectionCard {
    public static final String ID = "wocai:HuaJin";

    public HuaJin() {
        super(ID, CardType.SKILL, CardRarity.BASIC, CardTarget.SELF, 1, false);
        baseBlock = block = 6;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        deflect(player, true);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(3);
    }
}
