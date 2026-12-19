package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class LightParry extends DeflectionCard {
    public static final String ID = "wocai:LightParry";

    public LightParry() {
        super(ID, CardType.SKILL, CardRarity.COMMON, CardTarget.SELF, 0, false);
        baseBlock = block = 3;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        deflect(player, false);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(2);
    }
}
